# Sasha's Survival Expansion (SSE)

Minecraft Java Edition **1.17.1** mod for **Minecraft Forge**.

- Mod ID: `sashasurvival`
- Forge: `1.17.1-37.1.1`
- Java: **16**
- Build system: Gradle / ForgeGradle

## Build
Install a 64-bit JDK 16 and use the Gradle wrapper (or generate one with Gradle 7.3.1):

```bash
gradle genIntellijRuns
gradle build
```

The built jar is placed in `build/libs/`.

## Current implementation
- Mod bootstrap and deferred item registration.
- Initial food ingredients and prepared food items with hunger values.
- Alchemy ingredients: magic token, mob heart, dough mash, empty base and heart-strengthening intermediate.
- Mob heart drop hook.
- Basic item models, names and crafting recipes.

## Planned modules
- Full cooking chain and kitchen workstations.
- Alchemy table, distiller and potion effects.
- Material-tier multitool with selectable modes.
- More recipes, textures, sounds, advancements and machine GUIs.

This repository is the source project; features marked as planned are not represented as finished.
