package id.rpgweapons;

import org.bukkit.entity.Player;

@FunctionalInterface
public interface Skill {
    void cast(RpgWeaponsPlugin plugin, Player player, Weapon weapon);
}
