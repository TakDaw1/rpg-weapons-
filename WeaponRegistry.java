package id.rpgweapons;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class WeaponRegistry {

    private final RpgWeaponsPlugin plugin;
    private final NamespacedKey idKey;
    private final Map<String, Weapon> weapons = new LinkedHashMap<>();

    public WeaponRegistry(RpgWeaponsPlugin plugin) {
        this.plugin = plugin;
        this.idKey = new NamespacedKey(plugin, "weapon_id");

        add(new Weapon("pedang_api", "Pedang Api Naga", TextColor.color(0xFF5522),
                Material.DIAMOND_SWORD, Weapon.Type.SWORD, 9, 0.20, 1.75, 25, 6,
                Particle.FLAME, "Gelombang Api",
                "Melepaskan gelombang api yang membakar semua musuh di depan.",
                Skills::flameWave));

        add(new Weapon("tombak_petir", "Tombak Petir Zeus", TextColor.color(0x55CCFF),
                Material.BREEZE_ROD, Weapon.Type.SPEAR, 8, 0.25, 1.6, 30, 8,
                Particle.ELECTRIC_SPARK, "Tusukan Petir",
                "Melesat ke depan menembus musuh, lalu petir menyambar mereka.",
                Skills::thunderThrust));

        add(new Weapon("busur_angin", "Busur Angin Badai", TextColor.color(0xAAFFCC),
                Material.BOW, Weapon.Type.BOW, 10, 0.30, 1.5, 20, 5,
                Particle.CLOUD, "Hujan Panah (Sneak + Tembak)",
                "Menembakkan 3 panah sekaligus dengan jejak angin.",
                null));

        add(new Weapon("tongkat_es", "Tongkat Es Abadi", TextColor.color(0x88DDFF),
                Material.BLAZE_ROD, Weapon.Type.STAFF, 7, 0.15, 1.8, 35, 10,
                Particle.SNOWFLAKE, "Ledakan Beku",
                "Gelombang es di sekitarmu: melukai, memperlambat, dan membekukan musuh.",
                Skills::frostNova));

        add(new Weapon("kapak_bayangan", "Kapak Bayangan", TextColor.color(0xAA55FF),
                Material.NETHERITE_AXE, Weapon.Type.AXE, 12, 0.18, 2.0, 25, 7,
                Particle.SOUL_FIRE_FLAME, "Terjang Bayangan",
                "Menerjang menembus bayangan, melukai dan membutakan musuh di jalur.",
                Skills::shadowDash));
    }

    private void add(Weapon w) {
        weapons.put(w.id(), w);
    }

    public Weapon get(String id) {
        return weapons.get(id);
    }

    public Iterable<Weapon> all() {
        return weapons.values();
    }

    public Weapon identify(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        String id = item.getItemMeta().getPersistentDataContainer().get(idKey, PersistentDataType.STRING);
        return id == null ? null : weapons.get(id);
    }

    public ItemStack createItem(Weapon w) {
        ItemStack item = new ItemStack(w.material());
        ItemMeta meta = item.getItemMeta();

        meta.displayName(line(w.name(), w.color(), true));

        List<Component> lore = new ArrayList<>();
        lore.add(line(w.type().label + " Legendaris", NamedTextColor.GRAY, false));
        lore.add(Component.empty());
        lore.add(line("Damage: " + w.damage(), NamedTextColor.RED, false));
        lore.add(line("Crit: " + (int) (w.critChance() * 100) + "% (x" + w.critMultiplier() + ")", NamedTextColor.GOLD, false));
        lore.add(Component.empty());
        lore.add(line("Skill: " + w.skillName(), NamedTextColor.AQUA, false));
        lore.add(line(w.skillDesc(), NamedTextColor.DARK_AQUA, false));
        lore.add(line("Mana " + w.manaCost() + "  |  Cooldown " + w.cooldownSeconds() + "d", NamedTextColor.BLUE, false));
        meta.lore(lore);

        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_UNBREAKABLE);
        meta.getPersistentDataContainer().set(idKey, PersistentDataType.STRING, w.id());

        if (plugin.getConfig().getBoolean("custom-models", false)) {
            meta.setItemModel(new NamespacedKey("rpgweapons", w.id()));
        }

        item.setItemMeta(meta);
        return item;
    }

    private static Component line(String text, TextColor color, boolean bold) {
        return Component.text(text, color)
                .decoration(TextDecoration.ITALIC, false)
                .decoration(TextDecoration.BOLD, bold);
    }
}
