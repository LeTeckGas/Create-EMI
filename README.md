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

```
./gradlew build
```

The jar ends up in `build/libs/`. `./gradlew runClient` starts a dev client with Create and EMI.

## License

MIT. Layouts and animations are adapted from Create's JEI integration (MIT, © simibubi).
