package id.rpgweapons;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class RpgWeaponsPlugin extends JavaPlugin {

    private WeaponRegistry registry;
    private PlayerData data;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        registry = new WeaponRegistry(this);
        data = new PlayerData(this);

        getServer().getPluginManager().registerEvents(new CombatListener(this, registry, data), this);

        WeaponCommand cmd = new WeaponCommand(this, registry);
        getCommand("rpgweapon").setExecutor(cmd);
        getCommand("rpgweapon").setTabCompleter(cmd);

        // Regenerasi mana tiap detik
        Bukkit.getScheduler().runTaskTimer(this, data::regenTick, 20L, 20L);

        // HUD action bar tiap 5 tick saat memegang senjata RPG
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                Weapon w = registry.identify(p.getInventory().getItemInMainHand());
                if (w == null) continue;
                int mana = (int) data.getMana(p);
                int max = (int) data.max();
                int filled = (int) Math.round(10.0 * mana / max);
                Component bar = Component.text("Mana ", NamedTextColor.BLUE)
                        .append(Component.text("▮".repeat(filled), NamedTextColor.AQUA))
                        .append(Component.text("▮".repeat(10 - filled), NamedTextColor.DARK_GRAY))
                        .append(Component.text(" " + mana + "/" + max, NamedTextColor.WHITE));
                int combo = data.activeCombo(p);
                if (combo > 1) {
                    bar = bar.append(Component.text("   Combo x" + combo, NamedTextColor.GOLD));
                }
                p.sendActionBar(bar);
            }
        }, 5L, 5L);

        getLogger().info("RpgWeapons aktif dengan senjata RPG custom.");
    }
}
