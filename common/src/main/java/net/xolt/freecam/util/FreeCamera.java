package net.xolt.freecam.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.xolt.freecam.Freecam;
import net.xolt.freecam.ModPlatform;
import net.xolt.freecam.config.ModConfig;
import net.xolt.freecam.config.model.FairRestrictions;
import net.xolt.freecam.config.model.Perspective;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

//? if >=26.3
import net.minecraft.world.entity.MoveSimulationType;

import java.util.UUID;
import java.util.function.BooleanSupplier;

import static net.xolt.freecam.Freecam.MC;

@ApiStatus.Internal
@ApiStatus.AvailableSince("0.4.0")
public class FreeCamera extends AbstractClientPlayer {

    private static final double CHUNK_BORDER_MARGIN_BLOCKS = 24.0;
    private static final double SNAPBACK_CHUNK_MARGIN_BLOCKS = 16.0;

    private final BooleanSupplier hasInput;
    private final KeyboardInput keyboardInput;
    private final ClientInput dummyInput;

    private float yBob;
    private float xBob;
    private float yBobO;
    private float xBobO;

    public FreeCamera(int id, BooleanSupplier hasInputPredicate) {
        super(MC.level, new GameProfile(UUID.randomUUID(), "FreeCamera"));

        setId(id);
        setPose(Pose.SWIMMING);
        getAbilities().flying = true;
        hasInput = hasInputPredicate;
        keyboardInput = new KeyboardInput(MC.options);
        dummyInput = new ClientInput();
    }

    @Override
    public void tick() {
        getInput().tick();
        doMotion();
        super.tick();
        enforceSafeBounds();
    }

    private void enforceSafeBounds() {
        if (MC.player == null) {
            return;
        }
        double minY = getClientLevel().getMinY();
        if (getY() < minY) {
            setPos(getX(), minY, getZ());
        }
        double maxRange = FairRestrictions.maxCameraRangeBlocks(resolveActiveRenderDistance());
        if (!FairRestrictions.isWithinSafeHorizontalRange(MC.player.getX(), MC.player.getZ(), getX(), getZ(), maxRange + 2.0)) {
            Freecam.moveToPlayer();
            return;
        }
        if (!areChunksLoadedWithin(getX(), getZ(), SNAPBACK_CHUNK_MARGIN_BLOCKS)
                && areChunksLoadedWithin(MC.player.getX(), MC.player.getZ(), SNAPBACK_CHUNK_MARGIN_BLOCKS)) {
            Freecam.moveToPlayer();
        }
    }

    @Override
    public void move(@NotNull MoverType type, @NotNull Vec3 movement) {
        double dx = movement.x;
        double dy = movement.y;
        double dz = movement.z;

        double minY = getClientLevel().getMinY();
        if (getY() + dy < minY && dy < 0.0) {
            dy = Math.max(0.0, minY - getY());
        }

        double curX = getX();
        double curZ = getZ();

        if (MC.player != null) {
            double maxRange = FairRestrictions.maxCameraRangeBlocks(resolveActiveRenderDistance());
            double minX = MC.player.getX() - maxRange;
            double maxX = MC.player.getX() + maxRange;
            double minZ = MC.player.getZ() - maxRange;
            double maxZ = MC.player.getZ() + maxRange;

            dx = clampAxisToRange(curX, dx, minX, maxX);
            dz = clampAxisToRange(curZ, dz, minZ, maxZ);
        }

        dx = clampAxisToLoadedChunks(curX, curZ, dx, true);
        dz = clampAxisToLoadedChunks(curX + dx, curZ, dz, false);

        Vec3 currentDelta = getDeltaMovement();
        double velX = dx != movement.x ? 0.0 : currentDelta.x;
        double velY = dy != movement.y ? 0.0 : currentDelta.y;
        double velZ = dz != movement.z ? 0.0 : currentDelta.z;
        if (velX != currentDelta.x || velY != currentDelta.y || velZ != currentDelta.z) {
            setDeltaMovement(velX, velY, velZ);
        }

        super.move(type, new Vec3(dx, dy, dz));
    }

    private static double clampAxisToRange(double cur, double delta, double min, double max) {
        if (cur >= min && cur <= max) {
            double clamped = Math.max(min, Math.min(max, cur + delta));
            return clamped - cur;
        }
        if (cur < min) {
            return delta > 0.0 ? Math.min(delta, max - cur) : 0.0;
        }
        return delta < 0.0 ? Math.max(delta, min - cur) : 0.0;
    }

    private static boolean isChunkCacheModLoaded() {
        ModPlatform platform = ModPlatform.get();
        return platform.isModLoaded("bobby")
                || platform.isModLoaded("farsight")
                || platform.isModLoaded("nvidium");
    }

    private int resolveActiveRenderDistance() {
        int effectiveRd = MC.options.getEffectiveRenderDistance();
        int clientRd = MC.options.renderDistance().get();
        if (clientRd <= effectiveRd || MC.player == null) {
            return effectiveRd;
        }
        if (isChunkCacheModLoaded()) {
            return clientRd;
        }
        int playerChunkX = Math.floorDiv((int) Math.floor(MC.player.getX()), 16);
        int playerChunkZ = Math.floorDiv((int) Math.floor(MC.player.getZ()), 16);
        int offset = effectiveRd + 3;
        ClientChunkCache chunkSource = getClientLevel().getChunkSource();
        if (chunkSource.hasChunk(playerChunkX + offset, playerChunkZ)
                || chunkSource.hasChunk(playerChunkX - offset, playerChunkZ)
                || chunkSource.hasChunk(playerChunkX, playerChunkZ + offset)
                || chunkSource.hasChunk(playerChunkX, playerChunkZ - offset)
                || chunkSource.hasChunk(playerChunkX + offset, playerChunkZ + offset)
                || chunkSource.hasChunk(playerChunkX + offset, playerChunkZ - offset)
                || chunkSource.hasChunk(playerChunkX - offset, playerChunkZ + offset)
                || chunkSource.hasChunk(playerChunkX - offset, playerChunkZ - offset)) {
            return clientRd;
        }
        return effectiveRd;
    }

    private double clampAxisToLoadedChunks(double curX, double curZ, double delta, boolean xAxis) {
        if (delta == 0.0) {
            return 0.0;
        }
        if (isAxisSegmentLoaded(curX, curZ, delta, xAxis)) {
            return delta;
        }
        if (!areChunksLoadedAround(curX, curZ)) {
            if (MC.player != null) {
                double playerCoord = xAxis ? MC.player.getX() : MC.player.getZ();
                double curCoord = xAxis ? curX : curZ;
                if (curCoord < playerCoord && delta > 0.0) {
                    return Math.min(delta, playerCoord - curCoord);
                }
                if (curCoord > playerCoord && delta < 0.0) {
                    return Math.max(delta, playerCoord - curCoord);
                }
            }
            return 0.0;
        }
        double lo = 0.0;
        double hi = 1.0;
        for (int i = 0; i < 10; i++) {
            double mid = (lo + hi) * 0.5;
            if (isAxisSegmentLoaded(curX, curZ, delta * mid, xAxis)) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return delta * lo;
    }

    private boolean isAxisSegmentLoaded(double curX, double curZ, double delta, boolean xAxis) {
        double minX = (xAxis ? Math.min(curX, curX + delta) : curX) - CHUNK_BORDER_MARGIN_BLOCKS;
        double maxX = (xAxis ? Math.max(curX, curX + delta) : curX) + CHUNK_BORDER_MARGIN_BLOCKS;
        double minZ = (xAxis ? curZ : Math.min(curZ, curZ + delta)) - CHUNK_BORDER_MARGIN_BLOCKS;
        double maxZ = (xAxis ? curZ : Math.max(curZ, curZ + delta)) + CHUNK_BORDER_MARGIN_BLOCKS;
        return areChunksLoadedInBox(minX, maxX, minZ, maxZ);
    }

    private boolean areChunksLoadedAround(double x, double z) {
        return areChunksLoadedWithin(x, z, CHUNK_BORDER_MARGIN_BLOCKS);
    }

    private boolean areChunksLoadedWithin(double x, double z, double margin) {
        return areChunksLoadedInBox(x - margin, x + margin, z - margin, z + margin);
    }

    private boolean areChunksLoadedInBox(double minX, double maxX, double minZ, double maxZ) {
        int minChunkX = Math.floorDiv((int) Math.floor(minX), 16);
        int maxChunkX = Math.floorDiv((int) Math.floor(maxX), 16);
        int minChunkZ = Math.floorDiv((int) Math.floor(minZ), 16);
        int maxChunkZ = Math.floorDiv((int) Math.floor(maxZ), 16);
        ClientChunkCache chunkSource = getClientLevel().getChunkSource();
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!chunkSource.hasChunk(cx, cz)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isPositionWithinLoadedBounds(double x, double z) {
        if (MC.player == null) {
            return false;
        }

        double maxRange = FairRestrictions.maxCameraRangeBlocks(resolveActiveRenderDistance());
        if (!FairRestrictions.isWithinSafeHorizontalRange(MC.player.getX(), MC.player.getZ(), x, z, maxRange)) {
            return false;
        }

        return areChunksLoadedAround(x, z);
    }

    @Override
    public void copyPosition(@NotNull Entity entity) {
        applyPosition(new FreecamPosition(entity));
    }

    public void applyPosition(FreecamPosition position) {
        snapTo(position.x, position.y, position.z, position.yaw, position.pitch);
        xBob = getXRot();
        yBob = getYRot();
        xBobO = xBob;
        yBobO = yBob;
    }

    public void applyPerspective(Perspective perspective) {
        FreecamPosition position = new FreecamPosition(this);

        switch (perspective) {
            case INSIDE:
                break;
            case FIRST_PERSON:
                moveForwardUntilCollision(position, 0.4);
                break;
            case THIRD_PERSON_MIRROR:
                position.mirrorRotation();
            case THIRD_PERSON:
                moveForwardUntilCollision(position, -4.0);
                break;
        }
    }

    private boolean moveForwardUntilCollision(FreecamPosition position, double maxDistance) {
        boolean negative = maxDistance < 0;
        maxDistance = negative ? -1 * maxDistance : maxDistance;
        double increment = 0.1;

        for (double distance = 0.0; distance < maxDistance; distance += increment) {
            FreecamPosition oldPosition = new FreecamPosition(this);

            position.moveForward(negative ? -1 * increment : increment);
            applyPosition(position);

            if (!wouldNotSuffocateAtTargetPose(getPose())) {
                applyPosition(oldPosition);
                return distance > 0;
            }
        }

        return true;
    }

    private ClientLevel getClientLevel() {
        return (ClientLevel) level();
    }

    public boolean canRestorePosition() {
        return FairRestrictions.canRestoreTripod(
                getClientLevel().noCollision(this, getBoundingBox()),
                wouldNotSuffocateAtTargetPose(getPose())
        ) && getY() >= getClientLevel().getMinY() && isPositionWithinLoadedBounds(getX(), getZ());
    }

    public void spawn() {
        getClientLevel().addEntity(this);
    }

    public void despawn() {
        getClientLevel().removeEntity(getId(), RemovalReason.DISCARDED);
    }

    @Override
    protected void checkFallDamage(
        //? if <26.4-0
        /*double heightDifference,*/
        boolean onGround,
        @NotNull BlockState landedState,
        @NotNull BlockPos landedPosition
    ) {
    }

    //? if >=26.3 {
    @Override
    public @Nullable SwingDescription getCurrentSwing() {
        return MC.player.getCurrentSwing();
    }

    @Override
    public float getSwingAnimation(final float partialTicks) {
        return MC.player.getSwingAnimation(partialTicks);
    }

    @Override
    public boolean isSwinging() {
        return MC.player.isSwinging();
    }
    //? } else {
    /*@Override
    public float getAttackAnim(float tickDelta) {
        return MC.player.getAttackAnim(tickDelta);
    }
    *///? }

    @Override
    public int getUseItemRemainingTicks() {
        return MC.player.getUseItemRemainingTicks();
    }

    @Override
    public boolean isUsingItem() {
        return MC.player.isUsingItem();
    }

    @Override
    public boolean onClimbable() {
        return false;
    }

    @Override
    public boolean isInWater() {
        return false;
    }

    @Override
    public MobEffectInstance getEffect(@NotNull Holder<MobEffect> effect) {
        return MC.player.getEffect(effect);
    }

    @Override
    public @NotNull PushReaction getPistonPushReaction() {
        //~ if >=26.3 NORMAL -> PUSH_PULL
        return PushReaction.PUSH_PULL;
    }

    @Override
    public boolean canCollideWith(@NotNull Entity other) {
        return true;
    }

    @Override
    public void setPose(@NotNull Pose pose) {
        super.setPose(Pose.SWIMMING);
    }

    @Override
    protected boolean updateIsUnderwater() {
        this.wasUnderwater = this.isEyeInFluid(FluidTags.WATER);
        return this.wasUnderwater;
    }

    @Override
    protected void doWaterSplashEffect() {}

    private void doMotion() {
        switch (ModConfig.get().getFlightMode()) {
            case DEFAULT -> {
                getAbilities().setFlyingSpeed(0);
                Motion.doMotion(this, ModConfig.get().getHorizontalSpeed(), ModConfig.get().getVerticalSpeed());
            }
            case CREATIVE -> {
                getAbilities().setFlyingSpeed((float) ModConfig.get().getVerticalSpeed() / 10);

                if (this.isSneakKeyDown() ^ this.isJumpKeyDown()) {
                    int direction = this.isJumpKeyDown() ? 1 : -1;
                    this.setDeltaMovement(this.getDeltaMovement().add(0.0F, ((float) direction * this.getAbilities().getFlyingSpeed() * 3.0F), 0.0F));
                }
            }
        }
        getAbilities().flying = true;
        setOnGround(false);
    }

    @Override
    public float getViewXRot(float partialTick) {
        return this.getXRot();
    }

    @Override
    public float getViewYRot(float partialTick) {
        return this.getYRot();
    }

    @Override
    public boolean isEffectiveAi() {
        return true;
    }

    //? if >=26.3 {
    @Override
    public @NotNull MoveSimulationType getMoveSimulationType() {
        return MoveSimulationType.SERVER_AND_CLIENT;
    }
    //? } else {
    /*@Override
    public boolean canSimulateMovement() {
        return true;
    }
    *///? }

    @Override
    protected void applyInput() {
        Vec2 moveVector = getInput().getMoveVector();
        if (moveVector.lengthSquared() != 0.0F)
            moveVector = moveVector.scale(0.98F);
        applyInputHelper(moveVector, isJumpKeyDown());
    }

    private void applyInputHelper(Vec2 moveVector, boolean jumping) {
        this.xxa = moveVector.x;
        this.zza = moveVector.y;
        this.jumping = jumping;
        this.setSprinting((MC.options.keySprint.isDown() && this.isForwardKeyDown()) || (this.isForwardKeyDown() && this.isSprinting()));
        this.yBobO = this.yBob();
        this.xBobO = this.xBob();
        this.xBob = this.xBob() + (this.getXRot() - this.xBob()) * 0.5F;
        this.yBob = this.yBob() + (this.getYRot() - this.yBob()) * 0.5F;
    }

    private ClientInput getInput() {
        return hasInput.getAsBoolean() ? keyboardInput : dummyInput;
    }

    public boolean isForwardKeyDown() {
        return getInput().keyPresses.forward();
    }

    public boolean isBackwardKeyDown() {
        return getInput().keyPresses.backward();
    }

    public boolean isRightKeyDown() {
        return getInput().keyPresses.right();
    }

    public boolean isLeftKeyDown() {
        return getInput().keyPresses.left();
    }

    public boolean isJumpKeyDown() {
        return getInput().keyPresses.jump();
    }

    public boolean isSneakKeyDown() {
        return getInput().keyPresses.shift();
    }

    public float xBob() {
        return xBob;
    }

    public float yBob() {
        return yBob;
    }

    public float xBobO() {
        return xBobO;
    }

    public float yBobO() {
        return yBobO;
    }
}
