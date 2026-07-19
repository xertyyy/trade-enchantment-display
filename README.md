# Trade Enchantment Display — Minecraft 26.2 (Fabric)

Displays each enchanted book's name directly in the villager trade screen (no hovering needed),
with max-level books color-coded by emerald price — blue for the best deals down to red for the
worst.

> **Unofficial Minecraft 26.2 port** of [iMoonDay's Trade Enchantment Display](https://github.com/iMoonDay/TradeEnchantmentDisplay) (MIT License).
> Original mod by **iMoonDay** · 26.2 port by **xertyjmn**.

---

## Features

- **Names right in the trade screen.** When you open a librarian's trade GUI, the enchantment name
  is printed next to each enchanted book — read every offer at a glance, without hovering. The text
  refreshes automatically every time the trades reroll.
- **Price-based coloring.** Books at their **maximum** enchantment level are tinted by how good the
  emerald price is:
  - 🔵 **Blue** — best possible price
  - 🟢 **Green** — good price
  - 🟡 **Yellow** — medium price
  - 🔴 **Red** — bad price
  - Books below max level stay plain **white**.
- **Configurable in-game** via [Mod Menu](https://modrinth.com/mod/modmenu), the **J** keybind, or
  `/trade-display settings`: emerald price thresholds, all four colors, bold/italic/underline, and
  whether single-level enchantments (like Mending) are included.

> This port focuses on the in-screen trade display. The original mod's HUD offer-list and in-world
> floating-text features are **not** included in this build.

## Requirements

| Dependency | Required |
| --- | --- |
| [Fabric API](https://modrinth.com/mod/fabric-api) | ✅ |
| [Cloth Config](https://modrinth.com/mod/cloth-config) | ✅ |
| [Mod Menu](https://modrinth.com/mod/modmenu) | optional (config button) |

Minecraft **26.2** · Fabric Loader **0.19.3+** · Java **25+** · client-side only (works on vanilla servers).

## Building from source

Requires a JDK **25 or newer**.

```bash
./gradlew build
```

The finished jar is written to `build/libs/TradeEnchantmentDisplay-<version>.jar`.
Cloth Config and Mod Menu are resolved automatically from Maven; nothing needs to be downloaded by hand.

## Credits

- Original mod: **iMoonDay** — <https://github.com/iMoonDay/TradeEnchantmentDisplay>
- Minecraft 26.2 port: **xertyjmn**

## License

Released under the **MIT License** — see [LICENSE](LICENSE). The original copyright
(© 2024 iMoonDay) is preserved as required by MIT.
