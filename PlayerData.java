package id.rpgweapons;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerData {

    private final RpgWeaponsPlugin plugin;
    private final Map<UUID, Double> mana = new HashMap<>();
    private final Map<String, Long> cooldowns = new HashMap<>();
    private final Map<UUID, long[]> combos = new HashMap<>(); // [jumlah, waktuHitTerakhir]

    public PlayerData(RpgWeaponsPlugin plugin) {
        this.plugin = plugin;
    }

    public double max() {
        return plugin.getConfig().getDouble("mana.max", 100);
    }

    public double getMana(Player p) {
        return mana.getOrDefault(p.getUniqueId(), max());
    }

    public boolean consumeMana(Player p, double cost) {
        double cur = getMana(p);
        if (cur < cost) return false;
        mana.put(p.getUniqueId(), cur - cost);
        return true;
    }

    public void regenTick() {
        double add = plugin.getConfig().getDouble("mana.regen-per-second", 3);
        for (Player p : Bukkit.getOnlinePlayers()) {
            mana.put(p.getUniqueId(), Math.min(max(), getMana(p) + add));
        }
    }

    private String key(Player p, Weapon w) {
        return p.getUniqueId() + ":" + w.id();
    }

    public long cooldownRemaining(Player p, Weapon w) {
        Long end = cooldowns.get(key(p, w));
        return end == null ? 0 : Math.max(0, end - System.currentTimeMillis());
    }

    public void setCooldown(Player p, Weapon w) {
        cooldowns.put(key(p, w), System.currentTimeMillis() + w.cooldownSeconds() * 1000L);
    }

    /** Mencatat satu pukulan dan mengembalikan hitungan combo saat ini. */
    public int registerHit(Player p) {
        long window = plugin.getConfig().getLong("combo.window-ms", 2000);
        int maxCombo = plugin.getConfig().getInt("combo.max", 6);
        long now = System.currentTimeMillis();
        long[] c = combos.computeIfAbsent(p.getUniqueId(), k -> new long[]{0, 0});
        if (now - c[1] > window) c[0] = 0;
        c[0] = Math.min(maxCombo, c[0] + 1);
        c[1] = now;
        return (int) c[0];
    }

    public int activeCombo(Player p) {
        long[] c = combos.get(p.getUniqueId());
        if (c == null) return 0;
        long window = plugin.getConfig().getLong("combo.window-ms", 2000);
        return System.currentTimeMillis() - c[1] > window ? 0 : (int) c[0];
    }

    public void remove(UUID id) {
        mana.remove(id);
        combos.remove(id);
        cooldowns.keySet().removeIf(k -> k.startsWith(id.toString()));
    }
}
