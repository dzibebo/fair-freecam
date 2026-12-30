package net.xolt.freecam.config.model;

public final class FairRestrictions {
    private FairRestrictions() {}

    public static boolean canFreezePlayer(boolean integratedServer, boolean publishedToLan) {
        return integratedServer && !publishedToLan;
    }

    public static boolean blocksCameraInteraction(boolean freecamEnabled, boolean playerControlEnabled) {
        return freecamEnabled && !playerControlEnabled;
    }

    public static boolean canRestoreTripod(boolean collisionFree, boolean fitsPose) {
        return collisionFree && fitsPose;
    }

    public static double maxCameraRangeBlocks(int activeRenderDistanceChunks) {
        return Math.max(24.0, activeRenderDistanceChunks * 16.0);
    }

    public static boolean isWithinSafeHorizontalRange(
            double playerX,
            double playerZ,
            double targetX,
            double targetZ,
            double maxRangeBlocks
    ) {
        return Math.abs(targetX - playerX) <= maxRangeBlocks
                && Math.abs(targetZ - playerZ) <= maxRangeBlocks;
    }
}
