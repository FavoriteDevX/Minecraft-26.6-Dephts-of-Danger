#!/usr/bin/env python3
"""
Generator for every JSON resource of Depths of Danger (assets + data).

Keeps the list of items/blocks in one place and writes: blockstates, models, item definitions,
equipment assets, particles, sounds, the English language file, loot tables, recipes, tags,
enchantments, damage types and the Trapped Vault worldgen. Standard library only.

Usage:  python3 tools/generate_data.py
"""
from __future__ import annotations

import json
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/depthsofdanger"
MC_ASSETS = RES / "assets/minecraft"
DATA = RES / "data"
NS = "depthsofdanger"


def ns(path: str) -> str:
    return path if ":" in path else f"{NS}:{path}"


def write(path: Path, obj) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


# =========================================================================== catalog

SIMPLE_ITEMS = ["sun_hat", "dust_goggles", "turtle_shell_chestplate", "turtle_shell_leggings", "turtle_shell_boots",
                "fried_egg", "green_apple", "demolition_orders", "bullet"]
GUNS = ["revolver", "pistol", "assault_rifle", "sniper_rifle"]
COPPER_PIECES = ["helmet", "chestplate", "leggings", "boots"]
TRIM_MATERIALS = ["quartz", "iron", "netherite", "redstone", "copper", "gold", "emerald", "diamond", "lapis", "amethyst", "resin"]
# Oxidation tints multiply the vanilla copper textures (no Mojang PNG is copied).
OXIDATION_TINTS = {1: 0xFFE2C9B6, 2: 0xFFB9B5A0, 3: 0xFF97B3A2}
OXIDATION_NAMES = {1: "exposed", 2: "weathered", 3: "oxidized"}

LANG = {
    # ---------------------------------------------------------------- items and blocks
    "item.depthsofdanger.sun_hat": "Sun Hat",
    "item.depthsofdanger.dust_goggles": "Dust Goggles",
    "item.depthsofdanger.turtle_shell_chestplate": "Turtle Shell Chestplate",
    "item.depthsofdanger.turtle_shell_leggings": "Turtle Shell Leggings",
    "item.depthsofdanger.turtle_shell_boots": "Turtle Shell Boots",
    "item.depthsofdanger.fried_egg": "Fried Egg",
    "item.depthsofdanger.green_apple": "Green Apple",
    "item.depthsofdanger.demolition_orders": "Demolition Orders",
    "item.depthsofdanger.bullet": "Bullet",
    "item.depthsofdanger.revolver": "Revolver",
    "item.depthsofdanger.pistol": "Pistol",
    "item.depthsofdanger.assault_rifle": "Assault Rifle",
    "item.depthsofdanger.sniper_rifle": "Sniper Rifle",
    "block.depthsofdanger.gunpowder_trail": "Gunpowder Trail",
    "itemGroup.depthsofdanger": "Depths of Danger",
    # ---------------------------------------------------------------- effects and enchantments
    "effect.depthsofdanger.heatstroke": "Heatstroke",
    "effect.depthsofdanger.sandblind": "Sandblind",
    "effect.depthsofdanger.calm": "Calm",
    "effect.depthsofdanger.allergies": "Allergies",
    "enchantment.depthsofdanger.parry": "Parry",
    "enchantment.depthsofdanger.soulbound": "Soulbound",
    # ---------------------------------------------------------------- death messages
    "death.attack.depthsofdanger.stonecutter": "%1$s stepped on a stonecutter",
    "death.attack.depthsofdanger.stonecutter.player": "%1$s stepped on a stonecutter while fleeing %2$s",
    "death.attack.depthsofdanger.spikeTrap": "%1$s was impaled by a spike trap",
    "death.attack.depthsofdanger.spikeTrap.player": "%1$s was impaled by a spike trap while fighting %2$s",
    "death.attack.depthsofdanger.heatstroke": "%1$s collapsed from heatstroke",
    "death.attack.depthsofdanger.heatstroke.player": "%1$s collapsed from heatstroke while fighting %2$s",
    "death.attack.depthsofdanger.dehydration": "%1$s died of thirst",
    "death.attack.depthsofdanger.dehydration.player": "%1$s died of thirst while fighting %2$s",
    "death.attack.depthsofdanger.bullet": "%1$s was shot",
    "death.attack.depthsofdanger.bullet.player": "%1$s was shot by %2$s",
    "death.attack.depthsofdanger.bullet.item": "%1$s was shot by %2$s using %3$s",
    # ---------------------------------------------------------------- guns
    "item.depthsofdanger.gun.ammo": "Ammo: %s/%s",
    "item.depthsofdanger.gun.damage": " %s Damage (x1.5 headshots)",
    "item.depthsofdanger.gun.fire_rate": " %s Shots per second",
    "item.depthsofdanger.gun.automatic": " Full-auto: %s shots per second",
    "item.depthsofdanger.gun.range": " %s Blocks of range",
    "item.depthsofdanger.gun.reload_hint": "Use when empty to reload with Bullets",
    "item.depthsofdanger.gun.no_ammo": "Out of Bullets!",
    "item.depthsofdanger.gun.reloading": "Reloaded: %s/%s",
    "item.depthsofdanger.gun.empty": "Magazine empty - use again to reload",
    "item.depthsofdanger.sniper_rifle.scope": "Sneak to look through the scope",
    # ---------------------------------------------------------------- demolition orders
    "item.depthsofdanger.demolition_orders.marked": "Target marked at %s, %s, %s",
    "item.depthsofdanger.demolition_orders.no_target": "Use the orders on a block first to mark a target",
    "item.depthsofdanger.demolition_orders.wrong_dimension": "That target is in another dimension",
    "item.depthsofdanger.demolition_orders.dispatched": "Your creeper marches off: %s blocks to the target",
    "item.depthsofdanger.demolition_orders.tooltip.unmarked": "No target marked",
    "item.depthsofdanger.demolition_orders.tooltip.target": "Target: %s, %s, %s",
    "item.depthsofdanger.demolition_orders.tooltip.how": "Use on a block to mark it, then on a tamed creeper",
    # ---------------------------------------------------------------- messages
    "message.depthsofdanger.overheating": "You are overheating! Find shade, water, or wear a Sun Hat",
    "message.depthsofdanger.heatstroke": "Heatstroke! You are seeing things...",
    "message.depthsofdanger.cooled": "You cool down",
    "message.depthsofdanger.anvil_needs_iron": "Sneak and use %s Iron Ingots to repair the anvil",
    "message.depthsofdanger.soulbound_returned": "%s soulbound bundle(s) returned to you",
    "message.depthsofdanger.creeper_tamed": "The creeper is now yours!",
    "message.depthsofdanger.creeper_stays": "Your creeper will stay here",
    "message.depthsofdanger.creeper_follows": "Your creeper will follow you",
    # ---------------------------------------------------------------- tooltips
    "tooltip.depthsofdanger.quenches": "Quenches %s thirst",
    "tooltip.depthsofdanger.oxidation.fresh": "Copper: fresh",
    "tooltip.depthsofdanger.oxidation.exposed": "Copper: exposed",
    "tooltip.depthsofdanger.oxidation.weathered": "Copper: weathered (-0.5 armor)",
    "tooltip.depthsofdanger.oxidation.oxidized": "Copper: oxidized (-1 armor)",
    "tooltip.depthsofdanger.waxed": "Waxed",
    "subtitles.depthsofdanger.block.crying_obsidian.sob": "Crying Obsidian sobs",
    "tag.item.depthsofdanger.enchantable.shield": "Parry Shields",
    "tag.item.depthsofdanger.spike_trap_weapons": "Spike Trap Weapons",
    "tag.item.depthsofdanger.repairs_sun_hat": "Sun Hat Repair Materials",
}


# =========================================================================== assets

def gunpowder_trail():
    models = ASSETS / "models/block"
    for lit in (False, True):
        suffix = "_lit" if lit else ""
        for part in ("dot", "arm"):
            tex = f"{NS}:block/gunpowder_trail_{part}{suffix}"
            write(models / f"gunpowder_trail_{part}{suffix}.json", {
                "ambientocclusion": False,
                "textures": {"particle": f"{NS}:block/gunpowder_trail_dot{suffix}", "dust": tex},
                "elements": [{
                    "from": [0, 0.25, 0], "to": [16, 0.25, 16], "shade_direction_override": "up",
                    "faces": {"up": {"uv": [0, 0, 16, 16], "texture": "#dust"}, "down": {"uv": [0, 16, 16, 0], "texture": "#dust"}},
                }],
            })
    parts = []
    for lit in ("false", "true"):
        suffix = "_lit" if lit == "true" else ""
        parts.append({"when": {"lit": lit}, "apply": {"model": f"{NS}:block/gunpowder_trail_dot{suffix}"}})
        for direction, rot in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            apply = {"model": f"{NS}:block/gunpowder_trail_arm{suffix}"}
            if rot:
                apply["y"] = rot
            parts.append({"when": {direction: "true", "lit": lit}, "apply": apply})
    write(ASSETS / "blockstates/gunpowder_trail.json", {"multipart": parts})


def item_models():
    for item in SIMPLE_ITEMS:
        write(ASSETS / "models/item" / f"{item}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{item}"}})
        write(ASSETS / "items" / f"{item}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:item/{item}"}})
    # Guns: held like a gun (barrel forward), not like a sword.
    write(ASSETS / "models/item/gun.json", {
        "parent": "minecraft:item/generated",
        "display": {
            "thirdperson_righthand": {"rotation": [0, -90, 40], "translation": [0, 3.25, 1.5], "scale": [0.9, 0.9, 0.9]},
            "thirdperson_lefthand": {"rotation": [0, 90, -40], "translation": [0, 3.25, 1.5], "scale": [0.9, 0.9, 0.9]},
            "firstperson_righthand": {"rotation": [0, -80, -20], "translation": [-0.5, 5.5, -1.0], "scale": [0.85, 0.85, 0.85]},
            "firstperson_lefthand": {"rotation": [0, 80, 20], "translation": [-0.5, 5.5, -1.0], "scale": [0.85, 0.85, 0.85]},
        },
    })
    for gun in GUNS:
        write(ASSETS / "models/item" / f"{gun}.json", {"parent": f"{NS}:item/gun", "textures": {"layer0": f"{NS}:item/{gun}"}})
        write(ASSETS / "items" / f"{gun}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:item/{gun}"}})


def equipment():
    write(ASSETS / "equipment/turtle_shell.json", {"layers": {
        "humanoid": [{"texture": f"{NS}:turtle_shell"}],
        "humanoid_baby": [{"texture": f"{NS}:turtle_shell"}],
        "humanoid_leggings": [{"texture": f"{NS}:turtle_shell"}],
    }})
    for name in ("sun_hat", "dust_goggles"):
        write(ASSETS / f"equipment/{name}.json", {"layers": {
            "humanoid": [{"texture": f"{NS}:{name}"}],
            "humanoid_baby": [{"texture": f"{NS}:{name}"}],
        }})
    # Oxidized copper armor: the vanilla copper layers, tinted (dyeable with a fixed "undyed" color).
    for stage, tint in OXIDATION_TINTS.items():
        signed = tint - (1 << 32)
        layer = [{"texture": "minecraft:copper", "dyeable": {"color_when_undyed": signed}}, {"texture": f"{NS}:copper_patina_{stage}"}]
        write(ASSETS / f"equipment/copper_{OXIDATION_NAMES[stage]}.json", {
            "layers": {"humanoid": layer, "humanoid_baby": layer, "humanoid_leggings": layer},
            "trim_overrides": [{"palette": "minecraft:trim/copper_darker", "when": {"material": "minecraft:copper"}}],
        })


def copper_item_overrides():
    """Vanilla copper armor icons, tinted by the oxidation stage stored on the stack."""
    for piece in COPPER_PIECES:
        def definition(tint: int | None):
            def model(path):
                m = {"type": "minecraft:model", "model": path}
                if tint is not None:
                    m["tints"] = [{"type": "minecraft:constant", "value": tint - (1 << 32)}]
                return m
            return {
                "type": "minecraft:select",
                "property": "minecraft:trim_material",
                "cases": [{"when": f"minecraft:{t}", "model": model(f"minecraft:item/copper_{piece}_{t}_trim")} for t in TRIM_MATERIALS],
                "fallback": model(f"minecraft:item/copper_{piece}"),
            }
        write(MC_ASSETS / f"items/copper_{piece}.json", {"model": {
            "type": "minecraft:select",
            "property": "minecraft:component",
            "component": f"{NS}:oxidation",
            "cases": [{"when": stage, "model": definition(tint)} for stage, tint in OXIDATION_TINTS.items()],
            "fallback": definition(None),
        }})


def misc_assets():
    write(ASSETS / "particles/sand_gust.json", {"textures": [f"{NS}:sand_gust_0", f"{NS}:sand_gust_1", f"{NS}:sand_gust_2"]})
    write(ASSETS / "sounds.json", {
        "block.crying_obsidian.sob": {
            "subtitle": "subtitles.depthsofdanger.block.crying_obsidian.sob",
            "sounds": [{"name": "entity.ghast.ambient", "type": "event", "pitch": 3.4, "volume": 1.4}],
        },
    })
    write(ASSETS / "lang/en_us.json", dict(sorted(LANG.items())))


# =========================================================================== data

def item(name, count=None):
    out = {"id": ns(name)}
    if count:
        out["count"] = count
    return out


def recipes():
    d = DATA / NS / "recipe"

    def shaped(name, pattern, key, count=None, category="equipment"):
        write(d / f"{name}.json", {"type": "minecraft:crafting_shaped", "category": category, "key": key, "pattern": pattern,
                                   "result": item(name, count)})

    shaped("sun_hat", [" W ", "WWW"], {"W": "minecraft:wheat"})
    shaped("dust_goggles", ["LLL", "GCG"], {"L": "minecraft:leather", "G": "minecraft:glass_pane", "C": "minecraft:copper_ingot"})
    shaped("turtle_shell_chestplate", ["X X", "XXX", "XXX"], {"X": "minecraft:turtle_scute"})
    shaped("turtle_shell_leggings", ["XXX", "X X", "X X"], {"X": "minecraft:turtle_scute"})
    shaped("turtle_shell_boots", ["X X", "X X"], {"X": "minecraft:turtle_scute"})
    shaped("revolver", ["III", "CG ", " P "], {"I": "minecraft:iron_ingot", "C": "minecraft:copper_ingot", "G": "minecraft:gunpowder",
                                               "P": "#minecraft:planks"}, category="equipment")
    shaped("pistol", ["III", " RG", "  I"], {"I": "minecraft:iron_ingot", "R": "minecraft:redstone", "G": "minecraft:gunpowder"})
    shaped("assault_rifle", ["IIB", "RGI", "I  "], {"I": "minecraft:iron_ingot", "B": "minecraft:iron_block", "R": "minecraft:redstone",
                                                    "G": "minecraft:gunpowder"})
    shaped("sniper_rifle", ["S  ", "IID", " BI"], {"S": "minecraft:spyglass", "I": "minecraft:iron_ingot", "D": "minecraft:diamond",
                                                   "B": "minecraft:iron_block"})
    write(d / "bullet.json", {"type": "minecraft:crafting_shapeless", "category": "equipment",
                              "ingredients": ["minecraft:copper_ingot", "minecraft:gunpowder", "minecraft:iron_nugget"],
                              "result": item("bullet", 4)})
    write(d / "demolition_orders.json", {"type": "minecraft:crafting_shapeless", "category": "misc",
                                         "ingredients": ["minecraft:paper", "minecraft:gunpowder", "minecraft:redstone"],
                                         "result": item("demolition_orders")})
    for kind, time, xp in (("smelting", 200, 0.35), ("smoking", 100, 0.35), ("campfire_cooking", 600, 0.35)):
        name = "fried_egg" if kind == "smelting" else f"fried_egg_from_{kind}"
        write(d / f"{name}.json", {"type": f"minecraft:{kind}", "category": "food", "cookingtime": time, "experience": xp,
                                   "ingredient": "#minecraft:eggs", "result": item("fried_egg")})


def loot_tables():
    d = DATA / NS / "loot_table"
    write(d / "blocks/gunpowder_trail.json", {
        "type": "minecraft:block", "random_sequence": f"{NS}:blocks/gunpowder_trail",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "minecraft:gunpowder"}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
    })

    def entry(name, weight, lo=1, hi=1, extra=None):
        e = {"type": "minecraft:item", "name": ns(name), "weight": weight}
        mods = []
        if hi > 1:
            mods.append({"type": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}})
        if extra:
            mods.append(extra)
        if mods:
            e["modifier"] = mods
        return e

    write(d / "chests/trapped_vault.json", {
        "type": "minecraft:chest", "random_sequence": f"{NS}:chests/trapped_vault",
        "pools": [
            {"rolls": {"type": "minecraft:uniform", "min": 4, "max": 7}, "entries": [
                entry("minecraft:gunpowder", 20, 2, 8),
                entry("bullet", 16, 4, 12),
                entry("minecraft:tnt", 8, 1, 3),
                entry("minecraft:iron_spear", 6, extra={"type": "minecraft:set_damage", "damage": {"type": "minecraft:uniform", "min": 0.5, "max": 0.9}}),
                entry("minecraft:turtle_scute", 8, 1, 3),
                entry("minecraft:emerald", 10, 1, 5),
                entry("minecraft:gold_ingot", 10, 2, 6),
                entry("minecraft:diamond", 4, 1, 2),
                entry("green_apple", 6, 2, 4),
                entry("minecraft:golden_apple", 3),
                entry("minecraft:zombie_head", 3),
                entry("minecraft:skeleton_skull", 3),
                entry("minecraft:creeper_head", 1),
                entry("dust_goggles", 4),
                entry("sun_hat", 4),
                entry("demolition_orders", 2),
                entry("revolver", 3),
                entry("minecraft:name_tag", 3),
            ]},
            {"rolls": 1, "entries": [
                {"type": "minecraft:item", "name": "minecraft:book", "weight": 3,
                 "modifier": {"type": "minecraft:enchant_randomly", "options": f"{NS}:soulbound"}},
                {"type": "minecraft:item", "name": "minecraft:book", "weight": 4,
                 "modifier": {"type": "minecraft:enchant_randomly", "options": f"{NS}:parry"}},
                {"type": "minecraft:empty", "weight": 3},
            ]},
        ],
    })


def enchantments():
    d = DATA / NS / "enchantment"
    write(d / "parry.json", {
        "anvil_cost": 4, "description": {"translate": f"enchantment.{NS}.parry"},
        "max_cost": {"base": 45, "per_level_above_first": 10}, "max_level": 2,
        "min_cost": {"base": 15, "per_level_above_first": 10},
        "slots": ["hand"], "supported_items": f"#{NS}:enchantable/shield", "weight": 3,
    })
    write(d / "soulbound.json", {
        "anvil_cost": 8, "description": {"translate": f"enchantment.{NS}.soulbound"},
        "max_cost": {"base": 65, "per_level_above_first": 0}, "max_level": 1,
        "min_cost": {"base": 25, "per_level_above_first": 0},
        "slots": ["any"], "supported_items": "#minecraft:bundles", "weight": 1,
    })


def damage_types():
    d = DATA / NS / "damage_type"
    for name, message, exhaustion, effects in (
        ("stonecutter", "depthsofdanger.stonecutter", 0.1, "hurt"),
        ("spike_trap", "depthsofdanger.spikeTrap", 0.1, "hurt"),
        ("heatstroke", "depthsofdanger.heatstroke", 0.0, "burning"),
        ("dehydration", "depthsofdanger.dehydration", 0.0, "hurt"),
        ("bullet", "depthsofdanger.bullet", 0.1, "hurt"),
    ):
        write(d / f"{name}.json", {"effects": effects, "exhaustion": exhaustion, "message_id": message,
                                   "scaling": "when_caused_by_living_non_player"})


def tags():
    def tag(registry, path, values, namespace=NS):
        write(DATA / namespace / "tags" / registry / f"{path}.json", {"replace": False, "values": values})

    def optional(value):
        return {"id": value, "required": False}

    # items
    tag("item", "enchantable/shield", ["minecraft:shield"])
    tag("item", "spike_trap_weapons", ["#minecraft:spears"])
    tag("item", "repairs_sun_hat", ["minecraft:wheat"])
    tag("item", "piglin_safe_armor", ["minecraft:piglin_head"], "minecraft")
    tag("item", "head_armor", [f"{NS}:sun_hat", f"{NS}:dust_goggles"], "minecraft")
    tag("item", "chest_armor", [f"{NS}:turtle_shell_chestplate"], "minecraft")
    tag("item", "leg_armor", [f"{NS}:turtle_shell_leggings"], "minecraft")
    tag("item", "foot_armor", [f"{NS}:turtle_shell_boots"], "minecraft")
    tag("item", "trimmable_armor", [f"{NS}:turtle_shell_chestplate", f"{NS}:turtle_shell_leggings", f"{NS}:turtle_shell_boots"], "minecraft")
    tag("item", "enchantable/head_armor", [f"{NS}:sun_hat", f"{NS}:dust_goggles"], "minecraft")
    tag("item", "enchantable/chest_armor", [f"{NS}:turtle_shell_chestplate"], "minecraft")
    tag("item", "enchantable/leg_armor", [f"{NS}:turtle_shell_leggings"], "minecraft")
    tag("item", "enchantable/foot_armor", [f"{NS}:turtle_shell_boots"], "minecraft")
    tag("item", "enchantable/armor", [f"{NS}:sun_hat", f"{NS}:dust_goggles", f"{NS}:turtle_shell_chestplate",
                                      f"{NS}:turtle_shell_leggings", f"{NS}:turtle_shell_boots"], "minecraft")
    tag("item", "enchantable/durability", [f"{NS}:{g}" for g in GUNS], "minecraft")
    # blocks
    tag("block", "bullet_breakable", ["minecraft:glass", "minecraft:glass_pane", "minecraft:ice", optional("#c:glass_blocks"),
                                      optional("#c:glass_panes")])
    tag("block", "slippery_when_wet", ["minecraft:grass_block", "minecraft:dirt_path", "minecraft:podzol", "minecraft:mycelium",
                                       "minecraft:moss_block", "minecraft:coarse_dirt"])
    # entities
    tag("entity_type", "fights_back", ["minecraft:cow", "minecraft:mooshroom", "minecraft:pig", "minecraft:sheep", "minecraft:chicken",
                                       "minecraft:rabbit"])
    tag("entity_type", "fooled_by/zombie_head", ["minecraft:zombie", "minecraft:husk", "minecraft:drowned", "minecraft:zombie_villager"])
    tag("entity_type", "fooled_by/skeleton_skull", ["minecraft:skeleton", "minecraft:stray", "minecraft:bogged", optional("minecraft:parched")])
    tag("entity_type", "fooled_by/creeper_head", ["minecraft:creeper"])
    tag("entity_type", "fooled_by/wither_skeleton_skull", ["minecraft:wither_skeleton"])
    tag("entity_type", "non_controlling_rider", ["minecraft:creeper"], "minecraft")
    # biomes
    tag("worldgen/biome", "scorching", ["minecraft:desert", "minecraft:badlands", "minecraft:eroded_badlands", "minecraft:wooded_badlands"])
    tag("worldgen/biome", "has_sandstorms", ["minecraft:desert", "minecraft:badlands", "minecraft:eroded_badlands"])
    tag("worldgen/biome", "has_structure/trapped_vault", ["#minecraft:is_overworld"])
    # enchantments
    tag("enchantment", "tradeable", [f"{NS}:parry", f"{NS}:soulbound"], "minecraft")
    tag("enchantment", "on_random_loot", [f"{NS}:parry", f"{NS}:soulbound"], "minecraft")
    tag("enchantment", "non_treasure", [f"{NS}:parry"], "minecraft")
    tag("enchantment", "treasure", [f"{NS}:soulbound"], "minecraft")
    tag("enchantment", "tooltip_order", [f"{NS}:parry", f"{NS}:soulbound"], "minecraft")
    # damage types
    tag("damage_type", "is_projectile", [f"{NS}:bullet"], "minecraft")
    tag("damage_type", "bypasses_armor", [f"{NS}:heatstroke", f"{NS}:dehydration"], "minecraft")
    tag("damage_type", "bypasses_shield", [f"{NS}:heatstroke", f"{NS}:dehydration", f"{NS}:stonecutter"], "minecraft")
    tag("damage_type", "no_knockback", [f"{NS}:heatstroke", f"{NS}:dehydration", f"{NS}:stonecutter"], "minecraft")


def worldgen():
    d = DATA / NS / "worldgen"
    write(d / "structure/trapped_vault.json", {
        "type": f"{NS}:trapped_vault", "biomes": f"#{NS}:has_structure/trapped_vault",
        "spawn_overrides": {}, "step": "underground_structures",
    })
    write(d / "structure_set/trapped_vault.json", {
        "structures": [{"structure": f"{NS}:trapped_vault", "weight": 1}],
        "placement": {"type": "minecraft:random_spread", "salt": 26062026, "spacing": 24, "separation": 8},
    })


def main():
    for folder in (ASSETS / "models", ASSETS / "items", ASSETS / "blockstates", ASSETS / "equipment", MC_ASSETS / "items", DATA):
        if folder.exists():
            shutil.rmtree(folder)
    gunpowder_trail()
    item_models()
    equipment()
    copper_item_overrides()
    misc_assets()
    recipes()
    loot_tables()
    enchantments()
    damage_types()
    tags()
    worldgen()
    print("Resources written to", RES)


if __name__ == "__main__":
    main()
