package id.rpgweapons;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class WeaponCommand implements CommandExecutor, TabCompleter {

    private final RpgWeaponsPlugin plugin;
    private final WeaponRegistry registry;

    public WeaponCommand(RpgWeaponsPlugin plugin, WeaponRegistry registry) {
        this.plugin = plugin;
        this.registry = registry;
    }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] a) {
        if (a.length == 0) {
            s.sendMessage(Component.text("Gunakan: /rw <give|list|reload>", NamedTextColor.YELLOW));
            return true;
        }
        switch (a[0].toLowerCase()) {
            case "list" -> {
                s.sendMessage(Component.text("Senjata tersedia:", NamedTextColor.GOLD));
                for (Weapon w : registry.all()) {
                    s.sendMessage(Component.text(" - " + w.id() + " (" + w.name() + ")", w.color()));
                }
            }
            case "reload" -> {
                plugin.reloadConfig();
                s.sendMessage(Component.text("Config dimuat ulang.", NamedTextColor.GREEN));
            }
            case "give" -> {
                if (a.length < 2) {
                    s.sendMessage(Component.text("Gunakan: /rw give <id> [pemain]", NamedTextColor.YELLOW));
                    return true;
                }
                Weapon w = registry.get(a[1].toLowerCase());
                if (w == null) {
                    s.sendMessage(Component.text("Senjata tidak ditemukan. Cek /rw list", NamedTextColor.RED));
                    return true;
                }
                Player target = a.length >= 3 ? Bukkit.getPlayerExact(a[2]) : (s instanceof Player p ? p : null);
                if (target == null) {
                    s.sendMessage(Component.text("Pemain tidak ditemukan.", NamedTextColor.RED));
                    return true;
                }
                target.getInventory().addItem(registry.createItem(w));
                s.sendMessage(Component.text("Memberikan " + w.name() + " ke " + target.getName(), NamedTextColor.GREEN));
            }
            default -> s.sendMessage(Component.text("Subperintah tidak dikenal.", NamedTextColor.RED));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command cmd, String label, String[] a) {
        List<String> out = new ArrayList<>();
        if (a.length == 1) {
            for (String o : List.of("give", "list", "reload")) if (o.startsWith(a[0].toLowerCase())) out.add(o);
        } else if (a.length == 2 && a[0].equalsIgnoreCase("give")) {
            for (Weapon w : registry.all()) if (w.id().startsWith(a[1].toLowerCase())) out.add(w.id());
        } else if (a.length == 3 && a[0].equalsIgnoreCase("give")) {
            for (Player p : Bukkit.getOnlinePlayers()) out.add(p.getName());
        }
        return out;
    }
}
