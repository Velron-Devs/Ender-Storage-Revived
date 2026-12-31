This is an unofficial port of the original [EnderStorage](https://www.curseforge.com/minecraft/mc-mods/ender-storage-1-8) by [ChickenBones and covers1624](https://github.com/TheCBProject/EnderStorage).

Since the mod is licensed under MIT, I am allowed to fork and update it.

Changes from the original
-------------------------
- The mod id was changed to `endersolutions`.
- CodeChicken Lib is no longer required: the code the mod needs from it is integrated into the mod itself (`velrondevs.endersolutions.lib`).
- Ported to Minecraft 26.1.2 / NeoForge 26.1.2.120, using the new rendering, fluid and item APIs.
- Fixed the Ender Tank fluid not being kept when its chunk is loaded again.

EnderStorage
============
EnderStorage is a mod that offers a means to store your items in The END, causing them to be everywhere and nowhere at the same time. All EnderStorage makes use of the magic of colors to link storage with its little piece of The END. Any EnderStorage with the same color code share inventory (even across dimensions). Currently there are three types of storage, EnderChest, EnderPouch, and EnderTank.

EnderChests are a stationary type of EnderStorage. You can use dye on the wool pads on top of the chest to alter its color code. As an alternative, you can craft an EnderChest with three dyes to change the color code as well. EnderChests work as any other chest for the purposes of blocks that manipulate chests contents. This makes EnderChests an ideal way to transport items over vast distances in an instant.

EnderPouches are a mobile type of EnderStorage. You can use an EnderPouch on any EnderChest to change the pouch color code to match that of the chest. EnderPouches access the same inventory as their EnderChest counterparts, allowing easy access to your base resources right from your inventory.

EnderTanks are a stationary type of EnderStorage. You can use dye on the wool pads on top of the tank to alter its color code. EnderTanks work as a tank to store liquids. Right clicking on the dial on the front will change it between input (blue) and output (orange) mode.

Current recommended and latest builds can be found at http://chickenbones.net/Pages/links.html


Join us on IRC:
- Server: Esper.net
- Channel: #ChickenBones


Maven (JitPack): `https://jitpack.io`

```groovy
repositories {
    maven {
        url = "https://jitpack.io"
        content { includeGroup "com.github.Velron-Devs" }
    }
}

dependencies {
    implementation "com.github.Velron-Devs:Ender-Storage-Revived:1.0.0-neoforge-26.1.2"
}
```

Credits
-------
Huge thanks to ChickenBones, covers1624 and Ecu (Christopher R. Thompson) for creating EnderStorage, and to Rosethorns and Soaryn for the tank model and texture.

- Original mod by [ChickenBones and covers1624](https://github.com/TheCBProject/EnderStorage): [CurseForge](https://www.curseforge.com/minecraft/mc-mods/ender-storage-1-8)
- Ecu (Christopher R. Thompson): original idea, design, chest and pouch texture
- Rosethorns: tank model
- Soaryn: tank texture
- NeoForge 26.1.2 port by velrondevs

License
-------
Released under the MIT License, see [LICENSE.txt](LICENSE.txt).

Copyright (c) 2020 covers1624, ChickenBones, Christopher R. Thompson (Ecu)

Parts of the code in velrondevs.endersolutions.lib come from CodeChicken Lib (LGPL-2.1, Copyright (C) 2013 Chicken-Bones).
