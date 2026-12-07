package id.rpgweapons;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Event;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;

import java.util.concurrent.ThreadLocalRandom;

public final class CombatListener implements Listener {

    private final RpgWeaponsPlugin plugin;
    private final WeaponRegistry registry;
    private final PlayerData data;
    private final NamespacedKey arrowKey;

    public CombatListener(RpgWeaponsPlugin plugin, WeaponRegistry registry, PlayerData data) {
        this.plugin = plugin;
        this.registry = registry;
        this.data = data;
        this.arrowKey = new NamespacedKey(plugin, "arrow_weapon");
    }

    public void tag(AbstractArrow arrow, Weapon w) {
        arrow.getPersistentDataContainer().set(arrowKey, PersistentDataType.STRING, w.id());
        Effects.arrowTrail(plugin, arrow, w.particle());
    }

    // ---------- Skill (klik kanan) ----------

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Weapon w = registry.identify(e.getItem());
        if (w == null || w.skill() == null) return;

        e.setUseItemInHand(Event.Result.DENY);
        Player p = e.getPlayer();

        long remaining = data.cooldownRemaining(p, w);
        if (remaining > 0) {
            p.sendActionBar(Component.text("Cooldown: " + String.format("%.1f", remaining / 1000.0) + "d", NamedTextColor.RED));
            return;
        }
        if (!data.consumeMana(p, w.manaCost())) {
            p.sendActionBar(Component.text("Mana tidak cukup!", NamedTextColor.BLUE));
            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 0.6f);
            return;
        }
        data.setCooldown(p, w);
        w.skill().cast(plugin, p, w);
    }

    // ---------- Combat melee & panah ----------

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent e) {
        // Serangan jarak dekat
        if (e.getDamager() instanceof Player p) {
            Weapon w = registry.identify(p.getInventory().getItemInMainHand());
            if (w == null) return;

            if (e.getCause() == DamageCause.ENTITY_SWEEP_ATTACK) {
                e.setCancelled(true); // sweep vanilla dimatikan, kita pakai efek sendiri
                return;
            }
            if (e.getCause() != DamageCause.ENTITY_ATTACK || !(e.getEntity() instanceof LivingEntity target)) return;
            if (w.type() == Weapon.Type.BOW) {
                e.setDamage(1.0);
                return;
            }

            double charge = p.getAttackCooldown();
            double dmg = w.damage() * (0.25 + 0.75 * charge);

            int combo = data.registerHit(p);
            dmg *= 1.0 + 0.1 * (combo - 1);

            boolean crit = ThreadLocalRandom.current().nextDouble() < w.critChance();
            if (crit) dmg *= w.critMultiplier();

            boolean finisher = combo % 3 == 0;
            if (finisher) {
                dmg *= 1.3;
                Effects.slashArc(plugin, p, w.particle(), 2.4, 25);
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 0.7f);
            } else {
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_PLAYER_ATTACK_STRONG, 0.8f, 1.2f);
            }
            if (crit) p.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1f, 1f);

            e.setDamage(dmg);
            Effects.hitBurst(target.getLocation().add(0, 1, 0), w.particle(), crit || finisher);
            Combat.indicator(plugin, target, dmg, crit);
            return;
        }

        // Panah dari busur RPG
        if (e.getDamager() instanceof AbstractArrow arrow && arrow.getShooter() instanceof Player shooter
                && e.getEntity() instanceof LivingEntity target) {
            String id = arrow.getPersistentDataContainer().get(arrowKey, PersistentDataType.STRING);
            Weapon w = id == null ? null : registry.get(id);
            if (w == null) return;

            double power = Math.max(0.3, Math.min(1.0, arrow.getVelocity().length() / 3.0));
            double dmg = w.damage() * power;
            boolean crit = ThreadLocalRandom.current().nextDouble() < w.critChance();
            if (crit) dmg *= w.critMultiplier();

            e.setDamage(dmg);
            Effects.hitBurst(target.getLocation().add(0, 1, 0), w.particle(), crit);
            Combat.indicator(plugin, target, dmg, crit);
            shooter.playSound(shooter.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.6f, 1.6f);
        }
    }

    @EventHandler
    public void onShoot(EntityShootBowEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        Weapon w = registry.identify(e.getBow());
        if (w == null || w.type() != Weapon.Type.BOW) return;
        if (!(e.getProjectile() instanceof AbstractArrow arrow)) return;

        tag(arrow, w);

        if (p.isSneaking() && data.cooldownRemaining(p, w) <= 0 && data.consumeMana(p, w.manaCost())) {
            data.setCooldown(p, w);
            Skills.windVolley(plugin, p, w, arrow, this);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        data.remove(e.getPlayer().getUniqueId());
    }
}
