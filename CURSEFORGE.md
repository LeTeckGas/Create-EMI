# Create EMI

Adds **native EMI support** for [Create](https://www.curseforge.com/minecraft/mc-mods/create) and popular Create addons.
Create only ships a JEI plugin, so if you play with EMI *without* JEI, you lose Create's animated
recipe views, and many addon recipes don't show up at all. This mod fixes that.

## Features

All Create recipe types are shown in EMI, with the **animated 3D machine scenes** you know from JEI:

- **Press, Mixer, Millstone, Crushing Wheels, Saw, Deployer, Spout, Item Drain, Mechanical Crafter,
  Encased Fan and Blaze Burner** – each recipe shows its machine in motion
- **Sequenced Assembly** – every step as its own animated column (I, II, III …), with the loop count,
  the extra ingredient per step and the chance for junk
- **Fan processing** – Bulk Washing, Smoking, Blasting and Haunting
- **Mixing, Compacting, Automated Shapeless / Brewing / Packing / Crafting**
- **Sawing, Block Cutting, Sandpaper Polishing, Item Application, Deploying**
- **Spout Filling and Draining** – including generated recipes for buckets, bottles, potions and
  fluid containers from other mods
- **Mechanical Crafting** and **Mysterious Conversion**

Recipes are read from the game itself, so addons that use Create's own recipe types (e.g. Create O' Plenty,
Plenty O' Recipes), KubeJS scripts and datapacks are included automatically.

### Addon support

Addons that only ship JEI categories get native EMI views too. Each one is optional and only loads
when the addon is installed:

| Addon | What you get in EMI |
|---|---|
| Create Crafts & Additions | Charging (Tesla Coil), Rolling, Liquid Burning, charging/rolling assembly steps, Diamond Grit Sandpaper |
| Create Big Cannons | Basin Melting, Cannon Casting, Cannon Building, Drill Boring, Incomplete Cannon Blocks, munition crafting and deploying |
| Create: Enchantment Industry | Printing (enchanted books, names, banners, packages, copies), Grinding, printing/grinding assembly steps |
| Create: Dragons Plus | Bulk Coloring, Automated Coloring, Bulk Freezing, Bulk Sanding, Bulk Ending; with the Aether also Bulk Enchanting and Incubation |
| Create Aeronautics | Portable engine dyeing |
| Create: Nuclear | Bulk Enriching, Cryogenic Fan (in Bulk Freezing when Dragons Plus is installed) |

## Requirements

| Mod | Version |
|---|---|
| NeoForge | 1.21.1 (21.1.x) |
| [EMI](https://www.curseforge.com/minecraft/mc-mods/emi) | 1.1.x |
| [Create](https://www.curseforge.com/minecraft/mc-mods/create) | 6.0.x |
| Supported addons | optional |

**Client-side.** You don't need it on the server, but installing it there does no harm.

## FAQ

**I also have JEI installed. Will I see recipes twice?**
No. When JEI is installed, the JEI copies of Create's and the supported addons' categories are hidden,
so EMI shows only the native version.

**My addon uses Create machines but isn't in the list. Will its recipes show up?**
If it uses Create's own recipe types (pressing, mixing, sequenced assembly, …), yes, automatically.
Only addons with their own recipe types need extra support.

## Credits

- Create by **simibubi** and the Creators of Create (MIT) – layouts and animations are adapted from Create's JEI plugin
- Create Crafts & Additions, Create Big Cannons, Create: Enchantment Industry, Create: Dragons Plus,
  Create Aeronautics and Create: Nuclear by their respective authors
- EMI by **Emi** (MIT)
- This mod is not affiliated with or endorsed by any of them.

## License

MIT. The Create: Enchantment Industry and Create: Dragons Plus integrations are adapted from those
LGPL-3.0 mods and stay under LGPL-3.0.
