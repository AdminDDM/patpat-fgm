# PatPatFGM Support

PatPatFGM Support is a Fabric add-on that connects [PatPat](https://modrinth.com/mod/patpat) with [Female Gender Mod](https://modrinth.com/mod/female-gender). Aim at the chest of a player using the female model to play a separate pat animation. Patting their head or aiming elsewhere still works like normal PatPat.

<img src="ports/26.1.2/fabric/src/main/resources/assets/patpat_fgm_support/icon.png" alt="PatPatFGM Support icon" width="256">

## How to use it

Aim at the chest and use your usual PatPat controls (Shift + right-click by default). The targeted animation moves the part you're aiming at without showing the floating PatPat hand. Your character's arm swing follows your PatPat settings.

To choose whether other players can use targeted pats on you, assign **Toggle Targeted Pats** in **Options → Controls → Key Binds**. Look under **PatPatFGM Support**, or under **Gameplay** on Minecraft 1.21.11. The key is unbound by default. Your choice is saved, and normal PatPat still works when targeted pats are off.

## Installation and compatible versions

![Multiplayer setup: two clients with the mod, connected through a server with the plugin or mod](docs/multiplayer-setup.png)

Install **Fabric Loader** and **Fabric API**. Put the add-on, Female Gender Mod, and PatPat JARs from the same row below in your client's `mods` folder. If you're updating, remove the old add-on JAR first.

| Minecraft | PatPatFGM Support | Female Gender Mod | PatPat |
| --- | --- | --- | --- |
| 1.21.4 | [0.1.4](https://github.com/AdminDDM/patpat-fgm/releases/download/v1.0-Fabric/patpat-fgm-support-0.1.4-mc1.21.4-fabric.jar) | [`4.3.3+1.21.4`](https://modrinth.com/mod/female-gender/version/T31mEfNe) | [`1.3.1+1.21.4+fabric`](https://modrinth.com/mod/patpat/version/RgxSZon8) |
| 1.21.7 | [0.1.4](https://github.com/AdminDDM/patpat-fgm/releases/download/v1.0-Fabric/patpat-fgm-support-0.1.4-mc1.21.7-fabric.jar) | [`4.3.4+1.21.7`](https://modrinth.com/mod/female-gender/version/Z3yx6MPE) | [`1.3.1+1.21.7+fabric`](https://modrinth.com/mod/patpat/version/KNgGHAV5) |
| 1.21.11 | [0.1.4](https://github.com/AdminDDM/patpat-fgm/releases/download/v1.0-Fabric/patpat-fgm-support-0.1.4-mc1.21.11-fabric.jar) | [`5.0.0-Beta.3+1.21.11`](https://modrinth.com/mod/female-gender/version/W7WJBV1r) | [`1.3.1+1.21.11+fabric`](https://modrinth.com/mod/patpat/version/z8VBk6yE) |
| 26.1.2 | [0.1.5](https://github.com/AdminDDM/patpat-fgm/releases/download/v1.0-Fabric/patpat-fgm-support-0.1.5-mc26.1.2-fabric.jar) | [`5.1.0+mc26.1-fabric`](https://modrinth.com/mod/female-gender/version/jnoXV94n) or [`5.0.0+mc26.1-fabric`](https://modrinth.com/mod/female-gender/version/mQ0Hw48a) | [`1.3.1+26.1+fabric`](https://modrinth.com/mod/patpat/version/6x7D8Zul) |
| 26.2 | [0.1.5](https://github.com/AdminDDM/patpat-fgm/releases/download/v1.0-Fabric/patpat-fgm-support-0.1.5-mc26.2-fabric.jar) | [`5.1.0+mc26.2-fabric`](https://modrinth.com/mod/female-gender/version/kGufRJhA) or [`5.0.0+mc26.2-fabric`](https://modrinth.com/mod/female-gender/version/cmSsDqFq) | [`1.3.2+26.2+fabric`](https://modrinth.com/mod/patpat/version/VIFZrWcO) |
| 26.3 | [0.1.4](https://github.com/AdminDDM/patpat-fgm/releases/download/v1.0-Fabric/patpat-fgm-support-0.1.4-mc26.3-fabric.jar) | [`5.1.0+mc26.3-fabric`](https://modrinth.com/mod/female-gender/version/OvOq6gZ6) or [`5.0.0+mc26.3-fabric`](https://modrinth.com/mod/female-gender/version/9HvDgPhr) | [`1.3.2+26.3+fabric`](https://modrinth.com/mod/patpat/version/WVRk2pJA) |

Use Java 21 for Minecraft 1.21.x and Java 25 for Minecraft 26.x. If **Toggle Targeted Pats** is missing, check both dependencies against the table. The add-on does not register the key when either dependency is missing or does not match.

There is no build for Minecraft 26.4 because PatPat has no Fabric release for that version.

## Multiplayer

Without server support, only the player doing the pat sees the targeted effect. To share the effect and respect other players' toggle settings, install the matching version of this add-on on your **Fabric server**, or use [**Female Gender Paper**](https://github.com/AdminDDM/female-gender-paper) on **Paper**. The plugin is a separate download; see the [Paper build table](https://github.com/AdminDDM/female-gender-paper#downloads) for matching versions. Players need the client add-on to see the targeted effect.

![PatPatFGM multiplayer demo](docs/multiplayer.gif)

## Build from source

Each Minecraft version has its own project under `ports/<minecraft>/fabric`. For example, to build for 26.2:

```sh
./gradlew -p ports/26.2/fabric build
```

On Windows, use `gradlew.bat`. Use JDK 21 for 1.21.x or JDK 25 for 26.x. The JAR is written to the selected project's `build/libs` folder.

## License

The add-on's original code is [MIT licensed](LICENSE). Female Gender Mod and PatPat are separate projects and are not bundled in the add-on JAR.
