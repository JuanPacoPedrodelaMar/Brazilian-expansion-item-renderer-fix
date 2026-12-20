# Item Renderer Fix (Forge 1.20.1, client-side)

Some mods (e.g. Brazilian Expansion) replace the renderer for ALL dropped items with a subclass of
`ItemEntityRenderer` whose `render()` never calls `super.render()`. Mods that hook vanilla's
`ItemEntityRenderer.render` (Fast Items, etc.) are then silently bypassed.

This mod keeps a stock `ItemEntityRenderer` and hands it out for every dropped item EXCEPT the ones
in the allowlist, which keep the other mod's custom renderer.

Config: `config/itemrendererfix-client.toml`
- `enabled` (default true)
- `allowlist` (default `["brazilian_expansion:mapinguari_heart"]`)

## Build
Requires JDK 17. Then:  `./gradlew build`  -> `build/libs/itemrendererfix-forge-1.20.1-1.0.0.jar`
(First run downloads Forge/Minecraft; needs internet.)
