package id.rpgweapons;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class Skills {

    private Skills() {
    }

    /** Pedang Api: gelombang api melaju ke depan. */
    public static void flameWave(RpgWeaponsPlugin plugin, Player p, Weapon w) {
        World world = p.getWorld();
        Location eye = p.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        Vector right = dir.clone().crossProduct(new Vector(0, 1, 0));
        if (right.lengthSquared() < 1e-6) right = new Vector(1, 0, 0);
        right.normalize();
        final Vector side = right;

        world.playSound(eye, Sound.ENTITY_BLAZE_SHOOT, 1.2f, 0.8f);
        world.playSound(eye, Sound.ITEM_FIRECHARGE_USE, 1f, 0.7f);
        Effects.slashArc(plugin, p, Particle.FLAME, 2.2, 0);

        Set<UUID> hit = new HashSet<>();
        new BukkitRunnable() {
            int t = 0;
            final Location pos = eye.clone().add(dir.clone().multiply(1.5));

            @Override
            public void run() {
                if (t++ >= 10) {
                    cancel();
                    return;
                }
                pos.add(dir.clone().multiply(0.9));
                if (!pos.getBlock().isPassable()) {
                    world.spawnParticle(Particle.EXPLOSION, pos, 1);
                    cancel();
                    return;
                }
                for (double s = -1.5; s <= 1.5; s += 0.3) {
                    Location l = pos.clone().add(side.clone().multiply(s));
                    world.spawnParticle(Particle.FLAME, l, 2, 0.1, 0.2, 0.1, 0.02);
                    if (Math.abs(s) < 0.4) world.spawnParticle(Particle.LAVA, l, 1);
                }
                for (LivingEntity target : world.getNearbyLivingEntities(pos, 1.8)) {
                    if (Combat.valid(plugin, p, target) && hit.add(target.getUniqueId())) {
                        Combat.damage(plugin, p, target, w.damage() * 1.5);
                        target.setFireTicks(80);
                        Effects.hitBurst(target.getLocation().add(0, 1, 0), Particle.FLAME, false);
                    }
                }
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    /** Tombak Petir: melesat ke depan, lalu petir menyambar yang tertembus. */
    public static void thunderThrust(RpgWeaponsPlugin plugin, Player p, Weapon w) {
        World world = p.getWorld();
        Vector dir = Combat.flatDirection(p);
        p.setVelocity(dir.clone().multiply(1.6).setY(0.15));
        world.playSound(p.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.6f, 1.8f);
        world.playSound(p.getLocation(), Sound.ITEM_TRIDENT_THUNDER, 1f, 1.2f);

        Set<UUID> hit = new HashSet<>();
        List<LivingEntity> struck = new ArrayList<>();
        new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                if (!p.isOnline()) {
                    cancel();
                    return;
                }
                if (t++ >= 8) {
                    for (LivingEntity e : struck) {
                        if (e.isDead()) continue;
                        world.strikeLightningEffect(e.getLocation());
                        Combat.damage(plugin, p, e, w.damage() * 0.8);
                    }
                    cancel();
                    return;
                }
                Location c = p.getLocation().add(0, 1, 0);
                world.spawnParticle(Particle.ELECTRIC_SPARK, c, 15, 0.4, 0.5, 0.4, 0.1);
                world.spawnParticle(Particle.END_ROD, c, 3, 0.2, 0.3, 0.2, 0.02);
                for (LivingEntity e : world.getNearbyLivingEntities(c, 2.0)) {
                    if (Combat.valid(plugin, p, e) && hit.add(e.getUniqueId())) {
                        Combat.damage(plugin, p, e, w.damage() * 1.3);
                        struck.add(e);
                    }
                }
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    /** Tongkat Es: gelombang beku mengembang dari pemain. */
    public static void frostNova(RpgWeaponsPlugin plugin, Player p, Weapon w) {
        World world = p.getWorld();
        Location c = p.getLocation();
        world.playSound(c, Sound.BLOCK_GLASS_BREAK, 1.2f, 0.7f);
        world.playSound(c, Sound.ENTITY_PLAYER_HURT_FREEZE, 1f, 1f);
        Effects.ring(plugin, c, 6.0, 10, Particle.SNOWFLAKE);

        for (LivingEntity t : Combat.nearby(plugin, p, 6.0)) {
            Combat.damage(plugin, p, t, w.damage() * 1.4);
            t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 2));
            t.setFreezeTicks(160);
            Effects.hitBurst(t.getLocation().add(0, 1, 0), Particle.SNOWFLAKE, false);
        }
    }

    /** Kapak Bayangan: menerjang lurus menembus musuh. */
    public static void shadowDash(RpgWeaponsPlugin plugin, Player p, Weapon w) {
        World world = p.getWorld();
        Location start = p.getLocation();
        Vector dir = Combat.flatDirection(p);
        Location cur = start.clone();
        Set<UUID> hit = new HashSet<>();

        world.playSound(start, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 0.6f);
        for (double d = 0.5; d <= 7.0; d += 0.5) {
            Location next = start.clone().add(dir.clone().multiply(d));
            if (!next.getBlock().isPassable() || !next.clone().add(0, 1, 0).getBlock().isPassable()) break;
            cur = next;
            Location mid = cur.clone().add(0, 1, 0);
            world.spawnParticle(Particle.SMOKE, mid, 6, 0.3, 0.5, 0.3, 0.01);
            world.spawnParticle(Particle.SOUL_FIRE_FLAME, mid, 3, 0.2, 0.4, 0.2, 0.02);
            for (LivingEntity e : world.getNearbyLivingEntities(mid, 1.5)) {
                if (Combat.valid(plugin, p, e) && hit.add(e.getUniqueId())) {
                    Combat.damage(plugin, p, e, w.damage() * 1.6);
                    e.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0));
                    Effects.hitBurst(e.getLocation().add(0, 1, 0), Particle.SOUL_FIRE_FLAME, false);
                }
            }
        }
        cur.setYaw(start.getYaw());
        cur.setPitch(start.getPitch());
        p.teleport(cur);
        p.setFallDistance(0);
        world.playSound(cur, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1.4f);
        world.spawnParticle(Particle.POOF, cur.clone().add(0, 1, 0), 15, 0.3, 0.5, 0.3, 0.05);
    }

    /** Busur Angin: dua panah tambahan di kiri dan kanan. */
    public static void windVolley(RpgWeaponsPlugin plugin, Player p, Weapon w, AbstractArrow main, CombatListener listener) {
        for (int deg : new int[]{-10, 10}) {
            Vector v = main.getVelocity().clone().rotateAroundY(Math.toRadians(deg));
            p.getWorld().spawn(main.getLocation(), Arrow.class, a -> {
                a.setShooter(p);
                a.setVelocity(v);
                a.setCritical(main.isCritical());
                a.setPickupStatus(AbstractArrow.PickupStatus.CREATIVE_ONLY);
                listener.tag(a, w);
            });
        }
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ARROW_SHOOT, 1f, 1.5f);
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_PHANTOM_FLAP, 0.8f, 1.5f);
    }
}
