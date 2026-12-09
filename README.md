# Create EMI

Native [EMI](https://modrinth.com/mod/emi) integration for [Create](https://modrinth.com/mod/create)
on NeoForge 1.21.1.

Create ships recipe views only for JEI. This mod brings the same views to EMI:

- **Animated 3D machine scenes** – press, mixer, millstone, crushing wheels, saw, deployer,
  spout, item drain, mechanical crafter, encased fan and blaze burner.
- **Sequenced assembly** – every step as its own animated column (I, II, III …), loop count,
  extra ingredients per step and the junk chance.
- All Create recipe types: milling, crushing, pressing, bulk washing / smoking / blasting /
  haunting, mixing, compacting, automated shapeless / brewing / packing / crafting, sawing,
  block cutting, sandpaper polishing, item application, deploying, spout filling, draining,
  mechanical crafting and mysterious conversion.
- Generated spout and drain recipes for buckets, bottles, potions and fluid containers from other mods.
- Recipes that addons add to Create's own recipe types show up automatically.

### Supported addons

Addons that only ship JEI categories get native EMI views too. Each integration is optional and
only loads when its addon is installed:

| Addon | Categories |
|---|---|
| Create Crafts & Additions | Charging (tesla coil), Rolling, Liquid Burning, charging/rolling assembly steps, diamond grit sandpaper |
| Create Big Cannons | Basin Melting, Cannon Casting, Cannon Building, Drill Boring, Incomplete Cannon Blocks, munition crafting and deploying recipes |
| Create: Enchantment Industry | Printing (incl. enchanted books, names, banners, packages, copies), Grinding, printing/grinding assembly steps |
| Create: Dragons Plus | Bulk Coloring, Automated Coloring, Bulk Freezing, Bulk Sanding, Bulk Ending; with the Aether: Bulk Enchanting and Incubation |
| Create Aeronautics (Simulated) | Portable engine dyeing recipes |
| Create: Nuclear | Bulk Enriching; Cryogenic Fan (snow powder; shown in Bulk Freezing when Dragons Plus is installed) |

If JEI is installed alongside EMI, the JEI copies of these categories are hidden.

## Installation

Drop the jar into your `mods` folder next to Create and EMI. Addon integrations switch on by
themselves when the addon is installed; nothing needs to be configured.

## Requirements

| | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.x |
| Create | 6.0.x |
| EMI | 1.1.x |

The mod is client side only in practice, but it is safe to install on servers as well.

## For addon authors: sequenced assembly steps

Steps whose recipe extends one of Create's step recipes (pressing, filling, deploying, cutting)
use Create's animation automatically. Other step types fall back to a generic view that shows
the required machine and the step's extra ingredients. To draw your own step, register an
`AssemblyStep` for your recipe serializer:

```java
AssemblySteps.register(ResourceLocation.fromNamespaceAndPath("mymod", "my_step"), MyStep::new);
```

## Building

The addon integrations compile against the addon jars, which are not on a public maven.
Put these jars into `libs/` first (the folder is git-ignored):

- `createaddition-1.7.2.jar`
- `createbigcannons-5.11.7+mc.1.21.1.jar`
- `create-enchantment-industry-2.5.4b.jar`, `CreateDragonsPlus-1.11.9.jar`
- `createnuclear-2.0.2-neoforge.jar`
- `aether-1.21.1-1.5.10-neoforge.jar`
- `dev.simulated_team.simulated.simulated-neoforge-1.21.1-1.3.3.jar` (nested inside the Create Aeronautics jar under `META-INF/jarjar/`)

```
./gradlew build
```

The jar ends up in `build/libs/`. `./gradlew runClient` starts a dev client with Create and EMI.

## License

MIT, except the Create: Enchantment Industry and Create: Dragons Plus integrations
(`dev.createemi.compat.cei`, `dev.createemi.compat.cdp`), which are adapted from those LGPL mods and stay
under LGPL-3.0-or-later. Layouts and animations are adapted from the JEI integrations of Create (MIT, © simibubi)
and the addons listed above; see `THIRD_PARTY_NOTICES.md`.
