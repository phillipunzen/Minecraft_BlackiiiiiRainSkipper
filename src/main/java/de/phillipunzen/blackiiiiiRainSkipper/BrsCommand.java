package de.phillipunzen.blackiiiiiRainSkipper;

import net.kyori.adventure.text.Component;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class BrsCommand implements CommandExecutor, TabCompleter {

    private final BlackiiiiiRainSkipper plugin;

    public BrsCommand(BlackiiiiiRainSkipper plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sender.sendMessage(Component.text("/" + label + " <startvote|yes|no|reload>"));
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "startvote": {
                if (!sender.hasPermission("brs.startvote")) {
                    if (sender instanceof Player) ((Player) sender).sendMessage(Messages.prefix().append(Messages.noPermission((Player) sender)));
                    else sender.sendMessage("Keine Berechtigung.");
                    return true;
                }
                if (!(sender instanceof Player)) {
                    sender.sendMessage("Bitte als Spieler in der gewünschten Welt ausführen.");
                    return true;
                }
                Player player = (Player) sender;
                World world = player.getWorld();
                if (!plugin.isWorldEnabled(world)) {
                    player.sendMessage(Messages.prefix().append(Messages.worldNotEnabled(player)));
                    return true;
                }
                if (!world.hasStorm()) {
                    player.sendMessage(Messages.prefix().append(Messages.notRaining(player)));
                    return true;
                }
                if (plugin.getVoteManager().isNoRainActive(world)) {
                    long remaining = plugin.getVoteManager().getNoRainRemainingMillis(world);
                    player.sendMessage(Messages.prefix().append(Messages.rainBlockedRemaining(player, remaining)));
                    return true;
                }
                boolean started = plugin.getVoteManager().startVoteIfNotRunning(world, true);
                player.sendMessage(Messages.prefix().append(started ? Messages.voteStarted(player) : Messages.voteAlreadyRunning(player)));
                return true;
            }
            case "yes": {
                if (!(sender instanceof Player)) {
                    sender.sendMessage("Nur Spieler können abstimmen.");
                    return true;
                }
                plugin.getVoteManager().voteYes((Player) sender);
                return true;
            }
            case "no": {
                if (!(sender instanceof Player)) {
                    sender.sendMessage("Nur Spieler können abstimmen.");
                    return true;
                }
                plugin.getVoteManager().voteNo((Player) sender);
                return true;
            }
            case "reload": {
                if (!sender.hasPermission("brs.reload")) {
                    if (sender instanceof Player) ((Player) sender).sendMessage(Messages.prefix().append(Messages.noPermission((Player) sender)));
                    else sender.sendMessage("Keine Berechtigung.");
                    return true;
                }
                plugin.reload();
                if (sender instanceof Player p2) {
                    p2.sendMessage(Messages.prefix().append(Messages.reloadDone(p2)));
                } else {
                    sender.sendMessage("Config neu geladen.");
                }
                return true;
            }
            default:
                sender.sendMessage(Component.text("/" + label + " <startvote|yes|no|reload>"));
                return true;
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        List<String> list = new ArrayList<>();
        if (args.length == 1) {
            if (sender.hasPermission("brs.startvote")) list.add("startvote");
            list.add("yes");
            list.add("no");
            if (sender.hasPermission("brs.reload")) list.add("reload");
        }
        return list;
    }
}
