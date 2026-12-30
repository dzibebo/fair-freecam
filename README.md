# fair freecam

🍺 честный freecam на базе оригинального freecam 1.6.1, адаптированный специально для сервера foxward. | 🍹 a fair freecam built on original freecam 1.6.1, tailored specially for the foxward server.

---

🍹 данный форк создан **dzibebo** специально для сервера foxward.  
🌺 за основу взяты оригинальный [freecam](https://github.com/MinecraftFreecam/Freecam) (`1.6.1`) и наработки [fair freecam](https://github.com/balutaeugen/Fair_Freecam). при использовании или распространении обязательно указывайте ссылки на оригинальные репозитории и всех авторов!  
* 🧱 **честная коллизия** — камера не проходит сквозь блоки и сущностей (`noPhysics`, `BlockStateBaseMixin` и `InBlockOverlayMixin` удалены, поршни двигают камеру, позиции штатива проверяются на коллизию).
* 🗺️ **защита от x-ray по чанкам** — ванильное отсечение скрытых секций сохранено (`smartCull` не отключается), камера держится в квадрате реально загруженных и отрендеренных чанков и не опускается ниже дна мира (`minY`); поддерживаются моды кэша чанков (`bobby`, `farsight`, `nvidium` и др.).
* 🌊 **ванильный туман** — нормальный туман под водой, в лаве и рыхлом снеге без обходов (`showSubmersion` удалён).
* 🚫 **без чит-функций** — убраны `fullBright`, `outlinePlayer`, `KEY_OUTLINE_TOGGLE` и взаимодействия с миром от лица камеры; заморозка игрока работает только в приватной одиночной игре.
* 🕸️ **исправления upstream** — фикс вращающихся спавнеров мобов (`ClientLevelPlayersMixin`) и корректный расчёт чанков (`Math.floor`).

🧩 поддерживаемые версии (**fabric**): minecraft `26.2`, `26.3`, `26.4` (включая `26.4.1`).

---

🍷 this fork is maintained by **dzibebo** specially for the foxward server.  
🍥 it is based on the original [freecam](https://github.com/MinecraftFreecam/Freecam) (`1.6.1`) and [fair freecam](https://github.com/balutaeugen/Fair_Freecam). when reusing or redistributing, please always include links to both upstream repositories and credit all original authors!  
* 🧱 **fair collision** — the camera cannot fly through blocks or entities (`noPhysics`, `BlockStateBaseMixin`, and `InBlockOverlayMixin` removed, pistons move the camera, tripod restore validates collisions and pose).
* 🗺️ **anti-x-ray chunk boundary** — vanilla occlusion culling is preserved (`smartCull` stays enabled), the camera stays inside a square of actually loaded and rendered chunks and above world `minY`, with automatic support for chunk-cache mods (`bobby`, `farsight`, `nvidium`, etc.).
* 🌊 **vanilla fog** — normal water, lava, and powdered snow fog are preserved with no bypass (`showSubmersion` removed).
* 🚫 **no cheat features** — removed `fullBright`, `outlinePlayer`, `KEY_OUTLINE_TOGGLE`, and remote camera interactions; player freeze is restricted to private singleplayer worlds only.
* 🕸️ **upstream fixes** — includes the mob spawner spinning fix (`ClientLevelPlayersMixin`) and proper negative chunk coordinate handling (`Math.floor`).

🧩 supported versions (**fabric** only): minecraft `26.2`, `26.3`, `26.4` (including `26.4.1`).

---

### ссылки / links

* 🌐 **сайт:** [foxward.com](https://foxward.com)
* 💬 **discord:** [foxward.com/discord](https://foxward.com/discord)
* 📢 **telegram:** [t.me/foxward_srv](https://t.me/foxward_srv)
* 📦 **fair freecam (foxward):** [github.com/dzibebo/fair-freecam](https://github.com/dzibebo/fair-freecam)
* 🧭 **original freecam:** [github.com/MinecraftFreecam/Freecam](https://github.com/MinecraftFreecam/Freecam)
* 🛡️ **fair freecam (upstream):** [github.com/balutaeugen/Fair_Freecam](https://github.com/balutaeugen/Fair_Freecam)
* ⚙️ **requirements (fabric):** [fabric api](https://modrinth.com/mod/fabric-api) · [mod menu](https://modrinth.com/mod/modmenu) (optional)

---

### авторы / authors & credits

* **dzibebo** — автор форка, поддержка и адаптация под foxward / fork author, maintainer (foxward edition)

оригинальные авторы и проекты / original authors & upstream projects:
* **hashalite & Matt Sturgeon** — создатели оригинального мода [MinecraftFreecam/Freecam](https://github.com/MinecraftFreecam/Freecam) / creators of the original [Freecam](https://github.com/MinecraftFreecam/Freecam) mod
* **balutaeugen (m1dLL3)** — автор концепции и форка [balutaeugen/Fair_Freecam](https://github.com/balutaeugen/Fair_Freecam) / creator of the original [fair freecam](https://github.com/balutaeugen/Fair_Freecam) fork

---

<img src="assets/banner.jpg" alt="fair freecam" width="1920" />
