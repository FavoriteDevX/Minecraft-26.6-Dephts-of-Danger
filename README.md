# Minecraft-26.6-Depths-of-Danger: The Next Mojang Update

<img width="1600" height="900" alt="Depths of Danger cover" src="docs/cover.png" />

### Update 26.6: the survival & challenge update Mojang keeps postponing

**Making what Mojang refuses to do.**

> Fan project made by the community. It is not an official Minecraft product and is not approved by or associated with Mojang or Microsoft. All art and code in this repository are original.

### What's new at a glance

**New survival mechanics**
- 💧 **Thirst bar** above the hunger bar, with hydration, drinks, sipping from lakes and catching rain
- ☀️ **Heatstroke** in deserts and badlands, with **mirages** of mobs that aren't there
- 🌪️ **Sandstorms** in deserts (thick sand fog, *Sandblind*)
- 🥛 **Calm**: milk before bed lets you sleep with monsters nearby
- 🐝 **Bee allergies**: pollen makes you sneeze (honey cures it)

**The world fights back**
- 🐄 **Animals fight back** when you hit them
- 👻 **Phantom bombers** carry creepers and drop them on you
- ⚙️ **Stonecutters cut** whoever walks on them
- 🌧️ **Slippery wet grass** in the rain
- 😢 **Crying Obsidian sobs** on every pickaxe hit

**Traps and exploration**
- 🧨 **Gunpowder fuses**: pour gunpowder, light it, watch it run to the TNT
- 🔱 **Spear spike traps**: spears in dispensers stab instead of flying out
- 🏚️ **Trapped Vault**: a new buried structure full of traps and loot

**Gear, enchantments and food**
- 👒 **Sun Hat** · 🥽 **Dust Goggles**
- 🐢 **Full turtle armor** (chestplate, leggings, boots) with **Shell Guard**
- 🟩 **Copper armor oxidizes** as you wear it (scrape with an axe, wax with honeycomb)
- 🛡️ **Parry** (shields) · 🎒 **Soulbound** (bundles keep their items on death)
- 💀 **Mob head disguises** · 🟢 **Throwable slime balls** · 🐔 **Chicken parachute**
- 🌾 **Feather Falling saves crops** · 🔨 **Anvil repair with iron**
- 🍳 **Fried Egg** · 🍏 **Green Apple** · faster-to-eat snacks

**Firearms and tamed creepers**
- 🔫 **Revolver, Pistol, Assault Rifle and Sniper Rifle** (with scope), plus craftable **Bullets**
- 💚 **Tamed creepers**: feed them gunpowder, then send them to explode at a marked spot with **Demolition Orders**

Every item is detailed in the [full list of new inclusions](#list-of-new-inclusions), with [recipes](#recipes) and [screenshots](#every-feature-in-the-real-game) from the real game.

## I. The beginning: a survival game that stopped being dangerous

Survival in Minecraft is solved by the second night. Food is everywhere, water does not matter, the sun never hurts, cows never fight back and the only thing between you and a full chest is a hole in the ground. Players keep asking for the same thing in a hundred different ways: *make the world push back*.

The "Animating your Minecraft Ideas" series by GarrettTheCarrot is a good map of what they ask for: placeable gunpowder fuses, animals that fight back, sandstorms, desert hallucinations, phantoms carrying creepers, slime balls you can throw, full turtle armor, a keep-inventory enchantment for bundles, mob heads as disguises, parrying with shields, copper armor that oxidizes, green apples. **Depths of Danger takes only the ideas about survival and challenge** and builds them as a real update: new bars, new hazards, new traps, a new structure, new gear, and the tools to survive all of it.

It does not rebuild the game; it *adds* to official Minecraft (Java Edition) an update shaped like one of Mojang's own. And it runs: this repository compiles, produces a playable `.jar`, and is tested inside a real Minecraft server and a real Minecraft client.

## II. The middle: what Depths of Danger brings

### Every feature, in the real game

> Every image below comes from the real **Minecraft Java Edition 26.3** client running Depths of Danger, with the game in English. They were captured automatically by the in-game client test (`./gradlew runClientGameTest`), which plays each scene with real keyboard and mouse input. Nothing is edited or mocked up.

#### Installed and running

<table>
<tr>
<td width="50%"><img src="docs/screenshots/00_title_screen.jpg" alt="Title screen"><br><b>Title screen</b> — Minecraft Java 26.3 <i>(Modded)</i> with Fabric and Depths of Danger loaded.</td>
<td width="50%"><img src="docs/screenshots/02_creative_tab.jpg" alt="Creative tab"><br><b>Creative tab</b> — every new item, plus Parry and Soulbound books, in the <i>Depths of Danger</i> tab.</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/01_inventory.jpg" alt="Survival inventory"><br><b>Survival inventory</b> — the new gear, food, guns and books given with <code>/give</code>, rendered by the game.</td>
<td width="50%"><img src="docs/screenshots/03_thirst_bar.jpg" alt="Thirst bar"><br><b>Thirst bar</b> — water droplets right above the hunger bar; half a droplet is one point, yellow outlines are hydration.</td>
</tr>
</table>

#### Survival: thirst, heat and storms

<table>
<tr>
<td width="50%"><img src="docs/screenshots/04_sandstorm.jpg" alt="Sandstorm"><br><b>Sandstorm</b> — rain over a desert turns into a sandstorm: blowing sand, tan fog and <i>Sandblind</i>.</td>
<td width="50%"><img src="docs/screenshots/05_dust_goggles.jpg" alt="Dust Goggles"><br><b>Dust Goggles</b> — same storm with goggles on: the fog lifts, the sand keeps blowing.</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/06_heatstroke_mirage.jpg" alt="Heatstroke and a mirage"><br><b>Heatstroke and a mirage</b> — four minutes under the desert sun: <i>Heatstroke II</i>, murky thirst droplets, and a husk that isn't really there.</td>
<td width="50%"><img src="docs/screenshots/07_turtle_shell_guard.jpg" alt="Shell Guard"><br><b>Shell Guard</b> — full turtle armor; crouching pulls you into your shell (Resistance III).</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/08_sun_hat_oxidized_copper.jpg" alt="Sun Hat and oxidizing copper"><br><b>Sun Hat and oxidizing copper</b> — a Sun Hat, and copper armor at three stages: oxidized chestplate, weathered leggings, exposed boots.</td>
<td width="50%"></td>
</tr>
</table>

#### The world fights back

<table>
<tr>
<td width="50%"><img src="docs/screenshots/11_phantom_bomber.jpg" alt="Phantom bomber"><br><b>Phantom bomber</b> — a phantom carrying a creeper, about to drop it on you.</td>
<td width="50%"><img src="docs/screenshots/12_animals_fight_back.jpg" alt="Animals fight back"><br><b>Animals fight back</b> — punch a cow and it may charge back (angry particles).</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/13_mob_head_disguise.jpg" alt="Mob head disguise"><br><b>Mob head disguise</b> — wearing a zombie head, the husks around take you for one of their own (the test checks that none of them attacked).</td>
<td width="50%"><img src="docs/screenshots/14_tamed_creeper.jpg" alt="Tamed creeper"><br><b>Tamed creeper</b> — fed with gunpowder: hearts, and Demolition Orders in hand to send it off.</td>
</tr>
</table>

#### Traps and the Trapped Vault

<table>
<tr>
<td width="50%"><img src="docs/screenshots/09_gunpowder_fuse.jpg" alt="Gunpowder fuse"><br><b>Gunpowder fuse</b> — a poured trail burning toward two TNT blocks (the lit part glows).</td>
<td width="50%"><img src="docs/screenshots/10_spike_trap.jpg" alt="Spear spike trap"><br><b>Spear spike trap</b> — a redstone pulse makes the spear inside the dispenser stab the husk in front (it flashes red).</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/19_trapped_vault.jpg" alt="Trapped Vault"><br><b>Trapped Vault</b> — inside the buried vault: spawner, soul lanterns, the fuse line and the chest on its dais.</td>
<td width="50%"></td>
</tr>
</table>

#### Firearms

<table>
<tr>
<td width="50%"><img src="docs/screenshots/15_revolver.jpg" alt="Revolver"><br><b>Revolver</b> — fired at a target: smoke trail and recoil.</td>
<td width="50%"><img src="docs/screenshots/16_assault_rifle.jpg" alt="Assault Rifle"><br><b>Assault Rifle</b> — full-auto, holding the trigger.</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/17_sniper_scope.jpg" alt="Sniper Rifle"><br><b>Sniper Rifle</b> — sneaking looks through the scope.</td>
<td width="50%"><img src="docs/screenshots/18_chicken_parachute.jpg" alt="Chicken parachute"><br><b>Chicken parachute</b> — four leashed chickens slow the fall.</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/20_guns_third_person.jpg" alt="Guns in third person"><br><b>Armed</b> — Assault Rifle in the main hand, Revolver in the off hand, Dust Goggles on.</td>
<td width="50%"></td>
</tr>
</table>

### List of new inclusions

#### New survival bars and status effects

<div align="center">
<img src="docs/thirst_bar.png" width="560" alt="Thirst bar above the hunger bar">
<br><sub>The thirst bar in the real HUD: 6½ droplets left, the last two outlined in yellow (hydration).</sub>
</div>

| Feature | How it works |
|---|---|
| **Thirst bar** | Ten water droplets **right above the hunger bar** (air bubbles move up above it). Everything that makes you hungry (sprinting, jumping, fighting, mining) also makes you thirsty, and thirst drains slowly on its own — twice as fast under a scorching sun. A **yellow outline** shows hydration (thirst's version of saturation), drained first. At 3 droplets you can't sprint; at 0 you take dehydration damage like starvation (stops at 5 hearts on Easy, half a heart on Normal, kills on Hard). The droplets turn murky during heatstroke. |
| **Drinking** | Water Bottle +6, Milk +6, any other potion +4, stews +4, Honey +3, Green Apple +3, melon and apples +2, berries +1 (tooltips show it). **Sneak + use with an empty hand on water** to sip straight from a lake (+2, 15% chance of Hunger from murky water). **Look straight up in the rain** to catch raindrops. |
| **Heatstroke** | Standing in the open in a desert or badlands at midday builds up heat. After 2 minutes: **Overheating** (hunger and thirst drain faster). After 4: **Heatstroke** — waves of nausea, slow damage and **mirages**. Shade, water and nightfall cool you down; a **Water Bottle** cools you instantly; a **Sun Hat** stops the heat from building at all. |
| **Mirages** | Heatstroke makes you see husks, zombies, skeletons and creepers that aren't there. They look and sound real and walk toward you, but deal no damage, drop nothing, and vanish in a puff of hot air when you hit them or get close. A mirage creeper fizzles instead of exploding. *"I know you're not real."* |
| **Sandstorms** | Deserts and badlands never get rain: when the world gets a storm, they get a **sandstorm**. Outdoors, sand whips past sideways, the horizon disappears into a tan fog and you walk 15% slower (**Sandblind**). **Dust Goggles** keep your eyes clear. |
| **Calm** | A glass of **milk before bed** (applied after milk clears your effects) lets you fall asleep even with monsters nearby, for 5 minutes. |
| **Bee allergies** | A bee carrying pollen that flies close can set off **Allergies**: for 30 s you sneeze at random — "achoo", a spray cloud and a jolt that stops your sprint. A Honey Bottle clears it up. |

#### The world fights back

| Feature | How it works |
|---|---|
| **Animals fight back** | Hit a cow, mooshroom, pig, sheep, chicken or rabbit and there is a 40% chance it charges back instead of running (angry particles). Cows hit hardest, chickens peck. They land up to 2 hits in 10 s, then calm down. Babies never fight back. |
| **Phantom bombers** | One in four phantoms that come for players who skip sleep carries a **creeper**. When it swoops over its target it lets go — and the creeper lands already hissing. |
| **Stonecutters bite** | Walking on a stonecutter's spinning blade cuts you (1 heart, like magma burns). Sneak to cross safely. Mobs get cut too. |
| **Slippery wet grass** | While it rains, grass, dirt paths, podzol, mycelium and moss get slippery. Sneak to keep your footing. |
| **Crying Obsidian cries** | Mining Crying Obsidian makes a short sob on every pickaxe hit. |

#### Traps and exploration

| Feature | How it works |
|---|---|
| **Gunpowder fuses** | **Use gunpowder on the ground** to pour a trail. Trails link up (also one block up or down, like redstone) and with TNT. Light one with flint and steel, a fire charge, a flaming arrow, fire, lava or **a redstone signal**: the flame runs along at ~7 blocks per second and primes every TNT it reaches. Break the trail to cut the fuse. |
| **Spear spike traps** | A **spear in a dispenser** is not shot out: each redstone pulse thrusts it two blocks out of the dispenser's face, hitting everything there for the spear's melee damage (stone, copper, iron… netherite), then pulls it back in. One durability per stab. |
| **Trapped Vault** (new structure) | Buried deepslate vaults found by caving and mining (Y −40 to 16, any overworld biome). A one-block corridor of pressure plates sets off **spear traps from both walls**; inside, a **zombie spawner**, soul lanterns and the chest on a dais — behind a pressure plate wired to **gunpowder fuses that run to TNT hidden in the walls**. Cut the fuse or run. The chest holds bullets, TNT, scutes, mob heads, goggles, sun hats, revolvers, and **Soulbound** or **Parry** books. |

#### Survival gear

| Item | How it works |
|---|---|
| **Sun Hat** | Straw hat (1 armor). Stops heat from building up in the sun. |
| **Dust Goggles** | Copper-rimmed goggles (1 armor). No fog and no slowdown in sandstorms. |
| **Turtle Shell Chestplate, Leggings & Boots** | Finally, full turtle armor (vanilla Turtle Shell numbers: 6/5/2). Each piece swims faster (+50% total) and the chestplate improves your breath. **Full set + Turtle Shell helmet → Shell Guard**: crouch to pull into your shell — Resistance III while you stay behind it, at the cost of moving very slowly. |
| **Copper armor oxidizes** | The game's copper armor weathers like copper blocks: every minute you wear a piece there is a 10% chance it oxidizes a stage (×3 in rain or water): exposed → weathered (−0.5 armor) → oxidized (−1 armor), with greener and greener looks, worn and in the inventory. Hold the piece in your off hand and use an **axe** to scrape a stage off, or a **honeycomb** to wax it forever. |
| **Parry** (shield enchantment I–II) | Block within the first moments of raising your shield and you parry: melee attackers are thrown back and staggered (Slowness III + Weakness, 3 s); arrows fly back where you look. |
| **Soulbound** (bundle enchantment) | A bundle with Soulbound — and everything inside it — stays with you when you die. A keep-inventory you have to earn and fill wisely. |
| **Mob head disguises** | Wear a zombie head and zombies, husks, drowned and zombie villagers take you for one of their own; skeleton skull fools skeletons, strays and bogged; creeper head fools creepers; wither skeleton skull fools wither skeletons; piglin head works like gold for piglins. Hit one and that mob sees through it. |
| **Throwable slime balls** | Use a slime ball to throw it. Whatever it hits gets Slowness II for 3 s. |
| **Chicken parachute** | Hold the leads of 4 or more chickens and jump: their flapping slows your fall. |
| **Feather Falling saves crops** | Boots with Feather Falling don't trample farmland. |
| **Anvil repair** | Sneak and use 4 Iron Ingots on a chipped or damaged anvil to hammer it back one stage. |
| **Food** | **Fried Egg** (any egg in a furnace, smoker or campfire) and the **Green Apple** (rare drop from birch and cherry leaves, juicy: quenches thirst). Snack-sized foods — berries, cookies, melon, beetroot, fried eggs — are eaten twice as fast. |

#### Firearms (for players who love a challenge)

Shots are instant: the bullet travels along your aim, hits the first creature or block and leaves a smoke trail. **Headshots deal 50% more**. Bullets shatter glass and ice. Every gun holds a magazine of **Bullets** (crafted from copper, gunpowder and an iron nugget); **using an empty gun reloads it** from your inventory. Each shot kicks the camera up (recoil).

| Gun | Magazine | Damage | Fire rate | Range | Notes |
|---|---|---|---|---|---|
| **Revolver** | 6 | 8 | 1.7/s | 48 | Heavy kick, wooden grip. |
| **Pistol** | 12 | 5 | 3.3/s | 40 | Light and fast. |
| **Assault Rifle** | 30 | 4 | 6.7/s, **full-auto** | 64 | Hold use to fire. |
| **Sniper Rifle** | 5 | 20 | 0.7/s | 160 | **Sneak to look through the scope** (zoom). No spread while scoped. |

#### Tamed creepers

Creepers love gunpowder. **Feed one gunpowder** and there is a 1 in 3 chance it becomes yours (hearts). A tamed creeper never targets players, never despawns and follows you; sneak + use it with an empty hand to make it stay. Craft **Demolition Orders**, use them on a block to mark a target, then use them on your creeper: it **marches to the mark** — across a whole base, or to your friend's house on a server, as long as the way is loaded — and **blows up on arrival**. (Server admins keep the last word with the `mob_griefing` game rule.)

### Recipes

In the grid, each line is a crafting table row and a space is an empty slot.

| Result | Grid | Key |
|---|---|---|
| Sun Hat | ` W ` / `WWW` | W Wheat |
| Dust Goggles | `LLL` / `GCG` | L Leather · G Glass Pane · C Copper Ingot |
| Turtle Shell Chestplate | `X X` / `XXX` / `XXX` | X Turtle Scute |
| Turtle Shell Leggings | `XXX` / `X X` / `X X` | X Turtle Scute |
| Turtle Shell Boots | `X X` / `X X` | X Turtle Scute |
| Bullet ×4 | shapeless | Copper Ingot + Gunpowder + Iron Nugget |
| Revolver | `III` / `CG ` / ` P ` | I Iron Ingot · C Copper Ingot · G Gunpowder · P any Planks |
| Pistol | `III` / ` RG` / `  I` | I Iron Ingot · R Redstone · G Gunpowder |
| Assault Rifle | `IIB` / `RGI` / `I  ` | I Iron Ingot · B Iron Block · R Redstone · G Gunpowder |
| Sniper Rifle | `S  ` / `IID` / ` BI` | S Spyglass · I Iron Ingot · D Diamond · B Iron Block |
| Demolition Orders | shapeless | Paper + Gunpowder + Redstone |
| Fried Egg | furnace / smoker / campfire | any Egg |

**Where to find things:** *Green Apples* drop from birch and cherry leaves (1%). *Desert temples* hide Sun Hats, Dust Goggles and Bullets; *dungeons* and *mineshafts* Bullets, Revolvers and Fried Eggs; *weaponsmiths* Bullets, Pistols and Goggles. *Parry* and *Soulbound* books come from random loot (enchanted books), librarians and the **Trapped Vault**.

### New textures

<div align="center">
<img src="docs/textures.png" alt="Depths of Danger textures">
</div>

**About the art:** no Mojang PNG was copied or edited, because redistributing those files violates the EULA. Every texture is drawn pixel by pixel by [`tools/generate_textures.py`](tools/generate_textures.py), in the game's style: 16×16, short palettes lit from the top left, a 1 px outline in the material's darkest tone. Oxidized copper armor reuses the game's *own* copper textures at runtime, tinted by data files.

### How to play (3-step install)

1. Install **[Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or newer** for **Minecraft Java Edition 26.3**. The installer adds a "fabric-loader-26.3" profile to the official launcher.
2. Download **[Fabric API](https://modrinth.com/mod/fabric-api) 0.167.0+26.3** and **[`dist/depths-of-danger-0.1.0.jar`](dist/depths-of-danger-0.1.0.jar)** from this repository. Put both in Minecraft's `mods` folder:
   - Windows: `%appdata%\.minecraft\mods`
   - macOS: `~/Library/Application Support/minecraft/mods`
   - Linux: `~/.minecraft/mods`
3. Open the launcher, pick the Fabric profile and play. Trapped Vaults only appear in chunks that were not generated yet.

Everything is also in the **Depths of Danger** creative tab. To try things quickly (in a world with cheats on):

```
/locate structure depthsofdanger:trapped_vault
/give @s depthsofdanger:revolver
/give @s depthsofdanger:bullet 64
/give @s minecraft:enchanted_book[stored_enchantments={"depthsofdanger:soulbound":1}]
/weather rain   (then visit a desert: sandstorm)
```

**For development** (requires JDK 25):

```bash
./gradlew runClient           # opens the game with the update
./gradlew build               # builds build/libs/depths-of-danger-0.1.0.jar
./gradlew runGameTest         # tests inside a real Minecraft server
./gradlew runClientGameTest   # opens the real client, plays every scene and saves the screenshots above
```

### Proven in game, not just on paper

Every promise on this page has a test that runs inside Minecraft (`src/gametest`, 28 tests):

- thirst drains with exertion (hydration first), blocks sprinting at 3 droplets, and drinks refill it;
- two minutes of sun give Overheating, four give Heatstroke, a water bottle cools you, the Sun Hat counts as protection;
- mirages cannot hurt you and vanish when they attack or are hit; sandstorms blind you unless you wear goggles; milk makes you Calm; honey cures allergies;
- stonecutters cut walkers but not sneakers; Feather Falling saves farmland; an enraged cow really headbutts the player; phantoms carry and drop hissing creepers;
- a fuse burns along and primes TNT, redstone lights a fuse, gunpowder can be poured; a spear in a dispenser stabs, stays inside and loses durability; the Trapped Vault builds its corridor traps, fuses and TNT;
- Shell Guard gives Resistance III; four leashed chickens slow a fall; mob heads fool the right mobs until you hit them; soulbound bundles are held back on death and returned; Parry staggers; copper armor oxidizes and scrapes back; anvils repair; thrown slime balls slow; snacks are quick and crying obsidian sobs;
- a tamed creeper ignores players, marches to its orders and lights up; guns reload from your inventory and their bullets hit.

On top of that, the **client test** opens the real game (window, rendering, keyboard and mouse), creates a world and plays every scene shown above.

### Contributing

```
src/main/java/dev/depthsofdanger/
  registry/    items, blocks, effects, components, attachments, tags, sounds, worldgen
  gameplay/    thirst, heat, mirages, sandstorms, animals, phantoms, traps, gear, creepers...
  item/ block/ guns, demolition orders, gunpowder trail
  world/       the Trapped Vault structure
  mixin/       the few places where the game itself has to change
src/client/    thirst HUD, sandstorm fog and particles, tooltips
src/gametest/  in-game tests (server and client)
tools/         texture, JSON and README-image generators
```

1. **New item or block:** register it in `DDItems`/`DDBlocks`, add the id to `tools/generate_data.py` (model, recipe, translation) and draw the texture in `tools/generate_textures.py`.
2. Run `python3 tools/generate_data.py`, `python3 tools/generate_textures.py` and `./gradlew build runGameTest`, then open a pull request.

## III. The end: the world is dangerous again

Survival should mean surviving. With Depths of Danger you carry water into the desert, wear goggles when the sky turns brown, think twice before punching a cow, look up when you hear a phantom, read the floor before you step into a vault, and choose what goes into the one bundle you get to keep.

This is not a request for Mojang to do it. It is the update, done — compiling, tested and open to whoever wants to bring the next idea.

**Making what Mojang refuses to do.**

<sub>Depths of Danger 0.1.0 · Minecraft Java 26.3 (Fabric) · Code under the MIT license. Feature ideas inspired by viewer suggestions in GarrettTheCarrot's "Animating your Minecraft Ideas". "Minecraft" is a trademark of Mojang Synergies AB; this project is not affiliated with Mojang or Microsoft.</sub>
