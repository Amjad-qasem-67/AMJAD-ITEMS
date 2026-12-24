# AMJAD ITEMS

A client-side item encyclopedia and recipe explorer for Minecraft Java 1.16.5 (Fabric).

## Implemented in the first build
- Browse registered vanilla and installed-mod items.
- Live text search by translated item name or registry ID.
- Item details: registry ID, maximum stack size and durability.
- Persistent favorites and favorites-only filtering.
- Recipe output count lookup from the active world's loaded recipe manager.
- Grid/compact preference, last-search persistence and AMJAD purple/black UI.
- Open with **O**, favorite/unfavorite with **F**, close with **ESC**.
- Arabic and English keybind translations.

## Build
GitHub Actions builds the remapped distributable JAR on every push. The output is uploaded as the `AMJAD-ITEMS` workflow artifact.

## Install
Use the artifact JAR in the Minecraft 1.16.5 `mods` folder with Fabric Loader and Fabric API for 1.16.5.

## Important
Recipe lookup currently reports how many loaded recipes produce the selected item; a full ingredient-by-ingredient recipe viewer, acquisition guides, comparison tools, categories and additional screens are planned for later versions. Mod compatibility depends on each mod registering its items and recipes through Minecraft/Fabric registries.

Not affiliated with Mojang or Microsoft.
