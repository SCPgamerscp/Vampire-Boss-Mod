# Vampire Boss Mod — Rosetta, Crimson Rose Vampire

[日本語](./README.md) | [English](./README_EN.md)

A Gothic Lolita Vampire Boss mod for Minecraft Forge **1.20.1**.  
Features a fully animated GeckoLib 4 boss (**Rosetta**), a dedicated Gothic cathedral dungeon (**Blood Moon Cathedral**), a custom hostile mob (**Crimson Vampire Bat**), an original ~5-minute boss BGM track, and powerful boss drop equipment.

---

## Requirements

| Requirement | Version |
|---|---|
| Minecraft | `1.20.1` |
| Minecraft Forge | `47.3.0+` (`[47,)`) |
| **GeckoLib 4** (Required) | `4.4+` (`[4.4,)`) |
| Java (for building) | JDK 17 |

---

## Features

### 1. Boss: Rosetta, Crimson Rose Vampire (`vampireboss:vampire_boss`)

- **Base Stats**: Max HP `2500` / Armor `24` / Armor Toughness `12` / Attack Damage `27.0` / Knockback Resistance `0.85` / Single-Hit Damage Cap `200.0`
- **Core Mechanics**:
  - **Constant Regeneration**: Continuously regenerates HP, scaling higher when nearby targets suffer from the **Bleeding** effect.
  - **Sunlight Weakness**: Burns under direct sunlight.
  - **Eternal Midnight & Blood Moon**: Locks the sky to midnight with a dynamic crimson Blood Moon during battle; restores morning upon defeat.
  - **Irreversible Phase Progression**: Phases unlocked by HP thresholds never revert even if Rosetta heals (persisted in NBT).
  - **Attack Announcements & Custom BGM**: Displays attack names in chat and the action bar, accompanied by an original streaming boss BGM within 96 blocks.
- **Attack Moveset**:
  1. **Crimson Claw Cross-Slash** — High-damage melee cross slash
  2. **Crimson Rose 360° Barrage** — Full 3D spherical danmaku barrage
  3. **Crimson Dive** — High-speed aerial dive strike
  4. **Domain Expansion: Blood Moon Cathedral** — Expands her domain and summons **20 Crimson Vampire Bats** every 4 seconds
  5. **Scarlet Rain** — Barrage of blood spears raining from above
  6. **Blood Moon Cannon** — Devastating crimson energy beam
  7. **Crimson Phantom Slash** — Rapid phantom dash slashes
  8. **Scarlet Tempest** & **Berserk Danmaku: Crimson Storm Finale** — Vortex tornado followed by multi-wave 3D berserk danmaku

### 2. Custom Mob: Crimson Vampire Bat (`vampireboss:crimson_bat`)

- Original combat bats summoned during **Domain Expansion: Blood Moon Cathedral**.
- **Stats**: HP `24` / Armor `4` / Attack `7.5` (inflicts Bleeding & lifesteals on hit)
- **Traits**: Completely immune to Rosetta's own attacks, projectiles, and bleeding (no hurt flash; projectiles pass through), and automatically despawns after **3 minutes (3600 ticks)**.

### 3. Custom Dungeon: Blood Moon Cathedral (`vampireboss:blood_cathedral`)

- Generates naturally in the Overworld across the following biomes:
  - Dark Forest, Taiga, Old Growth Pine Taiga, Old Growth Spruce Taiga, Plains, Forest, Birch Forest, and Swamp
- Features a central altar chest guaranteed to contain the **Crimson Rose Chalice** to summon Rosetta, alongside two treasure chests (which can also contain **Withered Blood Roses**, **Potions of Anti-Heal Blessing Lv.1–2**, and **Potions of Holy Blessing Lv.1–2**).

### 4. Items & Equipment

| Item | ID | Description |
|---|---|---|
| **Crimson Rose Chalice** | `vampireboss:crimson_chalice` | Right-click to summon Rosetta. Found in the Blood Moon Cathedral altar chest or crafted (4 Gold Ingots, 1 Red Dye, 1 Nether Star, 1 Obsidian) |
| **Crimson Rose Rapier** | `vampireboss:crimson_rose_rapier` | Rosetta's signature rapier dropped upon defeat |
| **Night Princess's Bat Wings** | `vampireboss:night_princess_wings` | GeckoLib 3D animated chestplate-slot wings (Defense 20, Elytra glide, fall damage immunity, Night Vision/Speed/glide boost in darkness or at night). Empty-hand right-click while worn triggers wing-flap launch & mid-air glide boost |
| **Blood Rose Brooch** | `vampireboss:blood_rose_brooch` | Max durability `10000`. Prevents lethal damage with zero cooldown (costs 1 durability). Passive in inventory: Bleeding immunity, Strength, and 15% Lifesteal. Right-click casts **Blood Rose Ward** (8m AoE 10 magic damage + Bleeding II & self-heal, 10s cooldown) |
| **Withered Blood Rose** | `vampireboss:withered_blood_rose` | Brewing ingredient for **Potions of Anti-Heal Blessing**. Shapeless craft (1 Poppy, 1 Fermented Spider Eye, 1 Coal or Charcoal) or found in Blood Moon Cathedral treasure chests |
| **Rosetta Spawn Egg** | `vampireboss:vampire_boss_spawn_egg` | Creative/testing spawn egg for Rosetta |

### 5. Potions & Status Effects

#### Anti-Heal Blessing (`vampireboss:anti_heal_blessing`)
- While active, any damage you deal (melee, ranged, weapon skills, and bleeding DoT) inflicts **Anti-Heal** (`vampireboss:anti_heal`) on the target for **30 seconds** (lower-level hits will not overwrite an active higher-level debuff).
- Registered as a standard vanilla `Potion`, automatically supporting drinkable potions, Splash Potions, Lingering Potions, and Tipped Arrows.
- Emits dark crimson/arcane particles whenever a target's healing is suppressed—ideal for countering Rosetta's constant regeneration and lifesteal.

| Potion ID | Level (Heal Reduction) | Duration | Brewing Recipe |
|---|---|---|---|
| `vampireboss:anti_heal_blessing` | Lv.1 (**80%** reduction) | 3:00 | Awkward Potion + Withered Blood Rose |
| `vampireboss:long_anti_heal_blessing` | Lv.1 (**80%** reduction) | 8:00 | Lv.1 + Redstone |
| `vampireboss:strong_anti_heal_blessing` | Lv.2 (**90%** reduction) | 2:00 | Lv.1 (or Extended) + Glowstone Dust |
| `vampireboss:long_strong_anti_heal_blessing` | Lv.2 (**90%** reduction) | 5:00 | Lv.2 + Redstone |
| `vampireboss:ultimate_anti_heal_blessing` | Lv.3 (**95%** reduction) | 1:30 | Lv.2 (or Extended) + Withered Blood Rose |
| `vampireboss:long_ultimate_anti_heal_blessing` | Lv.3 (**95%** reduction) | 4:00 | Lv.3 + Redstone |

#### Holy Blessing (`vampireboss:holy_blessing`)
- Reduces **all incoming damage** by 75% at Level 1, and each additional level reduces remaining damage by a further 75% (`0.25^level`).
- Registered as a standard vanilla `Potion`, supporting drinkable potions, Splash Potions, Lingering Potions, and Tipped Arrows, with radiant holy light particles when mitigating damage.

| Potion ID | Level (Damage Reduction) | Duration | Brewing Recipe |
|---|---|---|---|
| `vampireboss:holy_blessing` | Lv.1 (**75%** reduction) | 3:00 | Awkward Potion + Golden Apple |
| `vampireboss:long_holy_blessing` | Lv.1 (**75%** reduction) | 8:00 | Lv.1 + Redstone |
| `vampireboss:strong_holy_blessing` | Lv.2 (**93.75%** reduction) | 2:00 | Lv.1 (or Extended) + Glowstone Dust |
| `vampireboss:long_strong_holy_blessing` | Lv.2 (**93.75%** reduction) | 5:00 | Lv.2 + Redstone |
| `vampireboss:ultimate_holy_blessing` | Lv.3 (**98.44%** reduction) | 1:30 | Lv.2 (or Extended) + Golden Apple |
| `vampireboss:long_ultimate_holy_blessing` | Lv.3 (**98.44%** reduction) | 4:00 | Lv.3 + Redstone |

---

## Installation

1. Install **Minecraft Forge 47.3.0+** for Minecraft `1.20.1`.
2. Place **GeckoLib 4 (4.4+)** in your `mods` folder.
3. Place the built `vampireboss-1.0.0.jar` in your `mods` folder and launch the game.

---

## Building from Source

With JDK 17 installed, run the following command in the project root:

```bash
./gradlew build
```

The compiled JAR will be output to `build/libs/vampireboss-1.0.0.jar`.

---

## Useful Commands

```mcfunction
# Locate a Blood Moon Cathedral
/locate structure vampireboss:blood_cathedral

# Summon Rosetta directly
/summon vampireboss:vampire_boss

# Give yourself the Crimson Rose Chalice
/give @s vampireboss:crimson_chalice

# Give yourself Withered Blood Roses
/give @s vampireboss:withered_blood_rose 16

# Give yourself Potions of Anti-Heal Blessing (Lv.1 / Lv.2 / Lv.3)
/give @s minecraft:potion{Potion:"vampireboss:anti_heal_blessing"}
/give @s minecraft:potion{Potion:"vampireboss:strong_anti_heal_blessing"}
/give @s minecraft:potion{Potion:"vampireboss:ultimate_anti_heal_blessing"}

# Give yourself Potions of Holy Blessing (Lv.1 / Lv.2 / Lv.3)
/give @s minecraft:potion{Potion:"vampireboss:holy_blessing"}
/give @s minecraft:potion{Potion:"vampireboss:strong_holy_blessing"}
/give @s minecraft:potion{Potion:"vampireboss:ultimate_holy_blessing"}
```

---

## License

MIT License
