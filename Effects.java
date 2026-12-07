package id.rpgweapons;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public final class Effects {

    private Effects() {
    }

    /** Animasi tebasan berbentuk busur di depan pemain (5 tick). */
    public static void slashArc(JavaPlugin plugin, Player p, Particle particle, double radius, double tiltDeg) {
        new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {
                if (!p.isOnline() || tick >= 5) {
                    cancel();
                    return;
                }
                Location eye = p.getEyeLocation();
                Vector dir = eye.getDirection().normalize();
                Vector right = dir.clone().crossProduct(new Vector(0, 1, 0));
                if (right.lengthSquared() < 1e-6) right = new Vector(1, 0, 0);
                right.normalize();

                double start = -70 + tick * 28;
                for (int i = 0; i <= 4; i++) {
                    double a = Math.toRadians(start + i * 7);
                    Vector off = dir.clone().multiply(Math.cos(a))
                            .add(right.clone().multiply(Math.sin(a)))
                            .multiply(radius);
                    off.rotateAroundAxis(dir, Math.toRadians(tiltDeg));
                    Location loc = eye.clone().add(off);
                    loc.getWorld().spawnParticle(particle, loc, 2, 0.05, 0.05, 0.05, 0.01);
                }
                tick++;
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    /** Cincin yang melebar dari titik pusat. */
    public static void ring(JavaPlugin plugin, Location center, double maxRadius, int ticks, Particle particle) {
        new BukkitRunnable() {
            int t = 1;

            @Override
            public void run() {
                if (t > ticks) {
                    cancel();
                    return;
                }
                double r = maxRadius * t / ticks;
                int points = (int) (r * 10) + 8;
                for (int i = 0; i < points; i++) {
                    double a = 2 * Math.PI * i / points;
                    Location l = center.clone().add(Math.cos(a) * r, 0.1, Math.sin(a) * r);
                    l.getWorld().spawnParticle(particle, l, 1, 0.05, 0.05, 0.05, 0.01);
                    if (i % 3 == 0) {
                        l.getWorld().spawnParticle(Particle.DUST, l, 1, 0, 0, 0, 0,
                                new Particle.DustOptions(Color.fromRGB(150, 220, 255), 1.4f));
                    }
                }
                t++;
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    public static void hitBurst(Location loc, Particle accent, boolean crit) {
        loc.getWorld().spawnParticle(accent, loc, crit ? 25 : 12, 0.3, 0.4, 0.3, 0.08);
        if (crit) {
            loc.getWorld().spawnParticle(Particle.CRIT, loc, 20, 0.3, 0.4, 0.3, 0.3);
            loc.getWorld().spawnParticle(Particle.ENCHANTED_HIT, loc, 15, 0.3, 0.4, 0.3, 0.3);
        }
    }

    public static void arrowTrail(JavaPlugin plugin, AbstractArrow arrow, Particle particle) {
        new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                if (!arrow.isValid() || arrow.isInBlock() || arrow.isOnGround() || t++ > 100) {
                    cancel();
                    return;
                }
                Location l = arrow.getLocation();
                l.getWorld().spawnParticle(particle, l, 3, 0.05, 0.05, 0.05, 0.01);
                l.getWorld().spawnParticle(Particle.END_ROD, l, 1, 0, 0, 0, 0);
            }
        }.runTaskTimer(plugin, 0, 1);
    }
}
