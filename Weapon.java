package id.rpgweapons;

import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;
import org.bukkit.Particle;

public record Weapon(
        String id,
        String name,
        TextColor color,
        Material material,
        Type type,
        double damage,
        double critChance,
        double critMultiplier,
        int manaCost,
        int cooldownSeconds,
        Particle particle,
        String skillName,
        String skillDesc,
        Skill skill) {

    public enum Type {
        SWORD("Pedang"), SPEAR("Tombak"), BOW("Busur"), STAFF("Tongkat Sihir"), AXE("Kapak");

        public final String label;

        Type(String label) {
            this.label = label;
        }
    }
}
