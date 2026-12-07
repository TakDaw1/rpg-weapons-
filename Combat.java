package id.rpgweapons;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class Combat {

    private Combat() {
    }

    public static boolean valid(RpgWeaponsPlugin plugin, Player attacker, Entity e) {
        if (!(e instanceof LivingEntity le)) return false;
        if (e.equals(attacker) || e instanceof ArmorStand || le.isDead()) return false;
        if (e instanceof Player && !plugin.getConfig().getBoolean("pvp", true)) return false;
        return true;
    }

    /** Damage dari skill (bukan serangan biasa), tidak memicu ulang perhitungan melee. */
    public static void damage(RpgWeaponsPlugin plugin, Player attacker, LivingEntity target, double amount) {
        if (target.isDead()) return;
        target.setNoDamageTicks(0);
        DamageSource src = DamageSource.builder(DamageType.MAGIC)
                .withCausingEntity(attacker)
                .withDirectEntity(attacker)
                .build();
        target.damage(amount, src);
        indicator(plugin, target, amount, false);
    }

    public static List<LivingEntity> nearby(RpgWeaponsPlugin plugin, Player p, double radius) {
        List<LivingEntity> out = new ArrayList<>();
        for (Entity e : p.getNearbyEntities(radius, radius, radius)) {
            if (valid(plugin, p, e) && e.getLocation().distance(p.getLocation()) <= radius) {
                out.add((LivingEntity) e);
            }
        }
        return out;
    }

    public static void indicator(RpgWeaponsPlugin plugin, LivingEntity target, double amount, boolean crit) {
        if (!plugin.getConfig().getBoolean("damage-indicators", true)) return;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        Location loc = target.getLocation().add(r.nextDouble(-0.4, 0.4), target.getHeight() + 0.3, r.nextDouble(-0.4, 0.4));
        String text = (crit ? "✦ " : "") + String.format("%.1f", amount);

        TextDisplay td = target.getWorld().spawn(loc, TextDisplay.class, d -> {
            d.text(Component.text(text, crit ? NamedTextColor.GOLD : NamedTextColor.RED, TextDecoration.BOLD));
            d.setBillboard(Display.Billboard.CENTER);
            d.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
            d.setShadowed(true);
            d.setPersistent(false);
        });

        new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                if (t++ >= 20 || !td.isValid()) {
                    td.remove();
                    cancel();
                    return;
                }
                td.teleport(td.getLocation().add(0, 0.06, 0));
            }
        }.runTaskTimer(plugin, 1, 1);
    }

    public static Vector flatDirection(Player p) {
        Vector d = p.getLocation().getDirection().setY(0);
        if (d.lengthSquared() < 1e-4) d = new Vector(0, 0, 1);
        return d.normalize();
    }
}
