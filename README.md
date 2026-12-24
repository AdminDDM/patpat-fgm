<img align="right" src="ports/26.1.2/fabric/src/main/resources/assets/patpat_fgm_support/icon.png" width="64" alt="PatPatFGM Support mod icon">

# PatPatFGM Support

PatPatFGM Support is an add-on that connects [PatPat](https://modrinth.com/mod/patpat) with [Female Gender Mod](https://modrinth.com/mod/female-gender). It adds targeted pats for supported parts of the player model. Regular PatPat interactions still work as usual.

## How to use it

Aim at a supported part and use your usual PatPat controls (Shift + right-click by default). Your character's arm swing still follows your PatPat settings.

Open **PatPatFGM Support Settings** through **Mod Menu** on Fabric or **Mods → PatPatFGM Support → Config** on Forge and NeoForge. You can also assign **Open PatPatFGM settings** in **Options → Controls → Key Binds**. The key is unbound by default. Starting with 0.1.6, you can independently toggle the hand animation and sound for targeted pats. You can also choose whether other players can use targeted pats on you. These settings do not affect regular pats.

## New in 0.1.7

One JAR per loader supports Minecraft **26.4 and 26.4.1** using PatPat 1.3.3 and Female Gender Mod 5.1.1. The settings screen uses the updated 26.4 rendering API. Separate Fabric 1.20.1 and 1.21.1 ports also use 0.1.7, with the older FGM 3.0.1 and 3.2.1 APIs respectively. Other previous builds remain unchanged. [Compatibility and QA results](docs/qa/26.4-26.4.1.md).

## Installation and compatible versions

Install the loader for your Minecraft version. **Fabric also requires Fabric API. For 26.4–26.4.1 use [Fabric API 0.170.1+26.4.1](https://modrinth.com/mod/fabric-api/version/PBs6hru1), which supports both game versions.** Put the add-on, Female Gender Mod, and PatPat JARs for the **same loader and Minecraft version** in your client’s `mods` folder. Remove the old add-on JAR when updating. See [GitHub Releases](https://github.com/AdminDDM/patpat-fgm/releases) for published downloads.

### Fabric

| Minecraft | PatPatFGM Support | Female Gender Mod | PatPat |
| --- | --- | --- | --- |
| 1.20.1 | **0.1.7** | [`1.20-3.0.1`](https://modrinth.com/mod/female-gender/version/nYZ0oktX) | [`1.3.1+1.20.1+fabric`](https://modrinth.com/mod/patpat/version/kyQpRZZb) |
| 1.21.1 | **0.1.7** | [`3.2.1+1.21`](https://modrinth.com/mod/female-gender/version/kJmjQvAS) | [`1.3.1+1.21.1+fabric`](https://modrinth.com/mod/patpat/version/TPDmfm0v) |
| 1.21.4 | **0.1.6** | [`4.3.3+1.21.4`](https://modrinth.com/mod/female-gender/version/T31mEfNe) | [`1.3.1+1.21.4+fabric`](https://modrinth.com/mod/patpat/version/RgxSZon8) |
| 1.21.7 | **0.1.6** | [`4.3.4+1.21.7`](https://modrinth.com/mod/female-gender/version/Z3yx6MPE) | [`1.3.1+1.21.7+fabric`](https://modrinth.com/mod/patpat/version/KNgGHAV5) |
| 1.21.11 | **0.1.6** | [`5.0.0-Beta.3+1.21.11`](https://modrinth.com/mod/female-gender/version/W7WJBV1r) | [`1.3.1+1.21.11+fabric`](https://modrinth.com/mod/patpat/version/z8VBk6yE) |
| 26.1.2 | **0.1.6** | [`5.1.0+mc26.1-fabric`](https://modrinth.com/mod/female-gender/version/jnoXV94n) or [`5.0.0+mc26.1-fabric`](https://modrinth.com/mod/female-gender/version/mQ0Hw48a) | [`1.3.1+26.1+fabric`](https://modrinth.com/mod/patpat/version/6x7D8Zul) |
| 26.2 | **0.1.6** | [`5.1.0+mc26.2-fabric`](https://modrinth.com/mod/female-gender/version/kGufRJhA) or [`5.0.0+mc26.2-fabric`](https://modrinth.com/mod/female-gender/version/cmSsDqFq) | [`1.3.2+26.2+fabric`](https://modrinth.com/mod/patpat/version/VIFZrWcO) |
| 26.3 | **0.1.6** | [`5.1.0+mc26.3-fabric`](https://modrinth.com/mod/female-gender/version/OvOq6gZ6) or [`5.0.0+mc26.3-fabric`](https://modrinth.com/mod/female-gender/version/9HvDgPhr) | [`1.3.2+26.3+fabric`](https://modrinth.com/mod/patpat/version/WVRk2pJA) |
| 26.4–26.4.1 | **0.1.7** (same JAR) | [5.1.1+mc26.4-fabric](https://modrinth.com/mod/female-gender/version/oaEcS7Po) | [1.3.3+26.4+fabric](https://modrinth.com/mod/patpat/version/cFubOcXN) |

### NeoForge

| Minecraft | NeoForge (minimum) | PatPatFGM Support | Female Gender Mod | PatPat |
| --- | --- | --- | --- | --- |
| 1.21.1 | 21.1.268 | **0.1.6** | [3.2.2](https://modrinth.com/mod/female-gender/version/kKffHCGl) | [1.3.1+1.21.1+neoforge](https://modrinth.com/mod/patpat/version/VKC3j9lS) |
| 26.1.2 | 26.1.2.97 | **0.1.6** | [5.1.0](https://modrinth.com/mod/female-gender/version/Nar4HZJg) or [5.0.0](https://modrinth.com/mod/female-gender/version/XKsS44UH) | [1.3.1+26.1+neoforge](https://modrinth.com/mod/patpat/version/IIqMBj5o) |
| 26.2 | 26.2.0.95 | **0.1.6** | [5.1.0](https://modrinth.com/mod/female-gender/version/WgF0CcA8) | [1.3.2+26.2+neoforge](https://modrinth.com/mod/patpat/version/ocYDiOAg) |
| 26.3 | 26.3.0.119 | **0.1.6** | [5.1.0](https://modrinth.com/mod/female-gender/version/vmBwjs72) | [1.3.2+26.3+neoforge](https://modrinth.com/mod/patpat/version/ZJRTKW7Z) |
| 26.4–26.4.1 | 26.4.0.34-beta (26.4); 26.4.1.5-beta (26.4.1) | **0.1.7** (same JAR) | [5.1.1+mc26.4-neoforge](https://modrinth.com/mod/female-gender/version/GnJJsKoy) | [1.3.3+26.4+neoforge](https://modrinth.com/mod/patpat/version/SOqFi4mJ) |

### Forge

| Minecraft | PatPatFGM Support | Female Gender Mod | PatPat |
| --- | --- | --- | --- |
| 1.20.1 | **0.1.6** | [3.1 release (CurseForge file 4896743)](https://www.curseforge.com/minecraft/mc-mods/female-gender-neoforge/files/4896743) | [1.3.1+1.20.1+forge](https://modrinth.com/mod/patpat/version/ukIOwIhP) |

Use **Java 17** for Minecraft 1.20.1, **Java 21** for the 1.21.x builds, and **Java 25** for the 26.x builds. The Forge 1.20.1 build was tested on Forge **47.4.28**. The Fabric 1.20.1 build was tested with Fabric Loader **0.18.4**, [Fabric API 0.92.13+1.20.1](https://modrinth.com/mod/fabric-api/version/yrEIcolH), and optional [Mod Menu 7.2.2](https://modrinth.com/mod/modmenu/version/lEkperf6). [Fabric 1.20.1 QA results](docs/qa/1.20.1-fabric.md). The Fabric 1.21.1 port was tested on Fabric Loader **0.18.4**, [Fabric API 0.116.19+1.21.1](https://modrinth.com/mod/fabric-api/version/xAFIszFy), and optional [Mod Menu 11.0.5](https://modrinth.com/mod/modmenu/version/6lgOkclV). [Fabric 1.21.1 QA results](docs/qa/1.21.1-fabric.md). If the add-on’s key binding is missing, check both dependencies against the matching row. The add-on does not register the key when either dependency is missing or does not match.

## Multiplayer

Without server support, only the player doing the pat sees the targeted effect. To share it and apply the recipient’s targeted-pats setting, install the matching add-on JAR on your modded server. Both interacting players need the client add-on for synchronized targeted effects. On a dedicated server, the add-on provides the relay; the two client dependencies do not need to be installed just to run that relay. On Paper, use [Female Gender Paper](https://github.com/AdminDDM/female-gender-paper#downloads) where a matching plugin build is available. The NeoForge ports for 26.1.2, 26.2, and 26.3 use the existing Paper protocol. Female Gender Paper 0.1.3 supports the Fabric 1.20.1 port with FGM 3.0.1 and PatPat 1.3.1; see the [Paper QA notes](https://github.com/AdminDDM/female-gender-paper/blob/main/docs/qa/1.20.1.md). Forge 1.20.1 is not covered by that Paper build. There is no matching Female Gender Paper build for Minecraft 1.21.1.

**26.4–26.4.1 NeoForge:** Female Gender Mod 5.1.1 has a dedicated-server startup crash in its own `WildfireLang` initialization, reproducible with Female Gender Mod alone. The add-on itself runs as a dependency-free server relay. Install FGM and PatPat on the clients; for an affected dedicated server, install the relay alone until the upstream issue is fixed. This workaround does not replace Female Gender Mod’s own server-side model synchronization.

![Multiplayer setup: two clients with the mod, connected through a server with the plugin or mod](docs/multiplayer-setup.png)

## Build from source

Each port has its own build under `ports/<minecraft>/<loader>/`. For example, to build NeoForge for 26.1.2:

```sh
./gradlew -p ports/26.1.2/neoforge build
./gradlew -p ports/1.20.1/fabric build
./gradlew -p ports/1.21.1/fabric build
```

On Windows use `gradlew.bat`. For Forge 1.20.1, use JDK 17 and a local [Gradle 8](https://docs.minecraftforge.net/en/fg-6.x/) installation: `gradle -p ports/1.20.1/forge build`. Build outputs are in the selected project’s `build/libs/` directory.

## License

The add-on's original code is [MIT licensed](LICENSE). Female Gender Mod and PatPat are separate projects and are not bundled in the add-on JAR.
