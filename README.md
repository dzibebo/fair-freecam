# fair freecam

🍺 честный freecam, собранный на базе оригинального freecam 1.6.1 специально для сервера foxward. | 🍹 a fair freecam built on original freecam 1.6.1 specially for the foxward server.

---

🍹 данный мод основан на последней версии оригинального freecam (`1.6.1`) и адаптирован под правила сервера foxward.  
🌺 все спорные и читерские функции вырезаны:
* 🧱 **честная коллизия** — камера больше не может летать сквозь блоки и сущностей (`noPhysics`, `BlockStateBaseMixin` и `InBlockOverlayMixin` удалены, поршни двигают камеру, позиции штатива проверяются на коллизию).
* 🌊 **ванильный туман** — нормальный подводный туман, лава и рыхлый снег сохраняются без обходов (`showSubmersion` удалён).
* 🚫 **без чит-визуалов и удалённых действий** — убраны `fullBright`, `outlinePlayer`, `KEY_OUTLINE_TOGGLE` и взаимодействия с миром от лица камеры; заморозка игрока работает только в приватной одиночной игре.
* 🕸️ **исправления upstream** — добавлен фикс вращающихся спавнеров мобов (`ClientLevelPlayersMixin`) и корректный расчёт чанков (`Math.floor`).

🧩 поддерживаемые версии (только **fabric**): minecraft `26.2`, `26.3`, `26.4` (включая `26.4.1`).  
📌 проект использует код оригинального **freecam** и наработки **fair freecam**. при распространении обязательно указывайте ссылки на оригинальные репозитории и всех авторов.

---

🍷 this mod is based on the latest original freecam (`1.6.1`) and tailored for the foxward server.  
🍥 all controversial and cheat-like features have been removed:
* 🧱 **fair collision** — the camera cannot fly through blocks or entities (`noPhysics`, `BlockStateBaseMixin`, and `InBlockOverlayMixin` removed, pistons move the camera, tripod restore validates collisions and pose).
* 🌊 **vanilla fog** — normal water, lava, and powdered snow fog are preserved with no bypass (`showSubmersion` removed).
* 🚫 **no cheat visuals or remote actions** — removed `fullBright`, `outlinePlayer`, `KEY_OUTLINE_TOGGLE`, and remote camera interactions; player freeze is restricted to private singleplayer worlds only.
* 🕸️ **upstream fixes** — includes the mob spawner spinning fix (`ClientLevelPlayersMixin`) and proper negative chunk coordinate handling (`Math.floor`).

🧩 supported versions (**fabric** only): minecraft `26.2`, `26.3`, `26.4` (including `26.4.1`).  
📌 this project builds upon the original **freecam** and **fair freecam**. when redistributing, please include links to the upstream repositories and credit all original authors.

---

### ссылки / links

* 🌐 **сайт:** [foxward.com](https://foxward.com)
* 💬 **discord:** [foxward.com/discord](https://foxward.com/discord)
* 📢 **telegram:** [t.me/foxward_srv](https://t.me/foxward_srv)

* 📦 **fair freecam (foxward):** [github.com/dzibebo/Fair_Freecam](https://github.com/dzibebo/Fair_Freecam)
* 🧭 **original freecam:** [github.com/MinecraftFreecam/Freecam](https://github.com/MinecraftFreecam/Freecam)
* 🛡️ **fair freecam (upstream):** [github.com/balutaeugen/Fair_Freecam](https://github.com/balutaeugen/Fair_Freecam)
* ⚙️ **requirements (fabric):** [fabric api](https://modrinth.com/mod/fabric-api) · [mod menu](https://modrinth.com/mod/modmenu) (optional)

---

### авторы / creators

* **dzibebo** — fork maintainer, foxward edition
* **m1dLL3 (balutaeugen)** — fair freecam author
* **hashalite & Matt Sturgeon** — original freecam authors

---

<img src="branding/banner.png" alt="fair freecam" width="1920" />
