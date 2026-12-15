# Forge 1.20.1 build

Use JDK 17 and a Gradle 8.x distribution with ForgeGradle 6 support:

```sh
gradle -p ports/1.20.1/forge build
```

The build produces `patpat-fgm-support-0.1.6-mc1.20.1-forge.jar` under `build/libs`. ForgeGradle reobfuscates the project for production Forge. The resource metadata requires Minecraft 1.20.1 and Forge 47.x.

Client dependencies:

- [PatPat 1.3.1 for Forge](https://modrinth.com/mod/patpat/version/ukIOwIhP)
- [Female Gender Mod 3.1 for Forge](https://www.curseforge.com/minecraft/mc-mods/female-gender-neoforge/files/4896743). This exact file declares the older internal mod ID `wildfire_gender` and version string `1.20.1-3.0.1`.

Open the settings via Forge's Mods screen or bind **Open PatPatFGM settings** in Controls. The key starts unbound. For server sync, install the add-on on the server as well.
