package de.phillipunzen.blackiiiiiRainSkipper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class VoteManager {
    private final BlackiiiiiRainSkipper plugin;

    private static class Session {
        int rainSession = 0;
        boolean voteActive = false;
        final Set<UUID> voted = new HashSet<>();
        int yes = 0;
        int no = 0;
        long noRainUntilMillis = 0L;
        long lastBlockedNotifyMillis = 0L;
    }

    private final Map<UUID, Session> perWorld = new ConcurrentHashMap<>();

    public VoteManager(BlackiiiiiRainSkipper plugin) {
        this.plugin = plugin;
    }

    private Session session(World world) {
        return perWorld.computeIfAbsent(world.getUID(), k -> new Session());
    }

    public void onRainStarted(World world) {
        if (!plugin.isWorldEnabled(world)) return;
        Session s = session(world);
        s.rainSession++;
        s.voteActive = false;
        s.voted.clear();
        s.yes = 0;
        s.no = 0;
    }

    public void onRainStopped(World world) {
        if (!plugin.isWorldEnabled(world)) return;
        Session s = session(world);
        s.voteActive = false;
        s.voted.clear();
        s.yes = 0;
        s.no = 0;
    }

    public boolean startVoteIfNotRunning(World world, boolean manual) {
        if (!plugin.isWorldEnabled(world)) return false;
        if (!world.hasStorm()) return false;
        if (isNoRainActive(world)) return false;
        Session s = session(world);
        if (s.voteActive) return false;
        s.voteActive = true;
        broadcastVotePrompt(world, manual);
        return true;
    }

    private void broadcastVotePrompt(World world, boolean manual) {
        SchedulerBridge.runAtWorld(plugin, world, () -> {
            for (Player p : world.getPlayers()) {
                Component prefix = Messages.prefix();
                p.sendMessage(prefix.append(Messages.voteHeader(p, manual)));
                Component yesBtn = Component.text(" [✓] ", NamedTextColor.GREEN)
                        .hoverEvent(HoverEvent.showText(Messages.hoverYes(p)))
                        .clickEvent(ClickEvent.runCommand("/brs yes"));
                Component noBtn = Component.text(" [X] ", NamedTextColor.RED)
                        .hoverEvent(HoverEvent.showText(Messages.hoverNo(p)))
                        .clickEvent(ClickEvent.runCommand("/brs no"));
                p.sendMessage(Messages.voteQuestion(p).append(yesBtn).append(noBtn));
                p.sendMessage(Messages.voteHintSlash(p));
            }
        });
    }

    public void voteYes(Player player) {
        World world = player.getWorld();
        if (!plugin.isWorldEnabled(world)) {
            player.sendMessage(Messages.prefix().append(Messages.worldNotEnabled(player)));
            return;
        }
        if (!world.hasStorm()) {
            player.sendMessage(Messages.prefix().append(Messages.notRaining(player)));
            return;
        }
        if (isNoRainActive(world)) {
            long remaining = getNoRainRemainingMillis(world);
            player.sendMessage(Messages.prefix().append(Messages.rainBlockedRemaining(player, remaining)));
            return;
        }
        Session s = session(world);
        if (!s.voteActive) {
            player.sendMessage(Messages.prefix().append(Messages.noActiveVote(player)));
            return;
        }
        if (!s.voted.add(player.getUniqueId())) {
            player.sendMessage(Messages.prefix().append(Messages.alreadyVoted(player)));
            return;
        }
        s.yes++;
        sendProgress(world, s);
        checkThresholdAndMaybeSkip(world, s);
    }

    public void voteNo(Player player) {
        World world = player.getWorld();
        if (!plugin.isWorldEnabled(world)) {
            player.sendMessage(Messages.prefix().append(Messages.worldNotEnabled(player)));
            return;
        }
        if (!world.hasStorm()) {
            player.sendMessage(Messages.prefix().append(Messages.notRaining(player)));
            return;
        }
        if (isNoRainActive(world)) {
            long remaining = getNoRainRemainingMillis(world);
            player.sendMessage(Messages.prefix().append(Messages.rainBlockedRemaining(player, remaining)));
            return;
        }
        Session s = session(world);
        if (!s.voteActive) {
            player.sendMessage(Messages.prefix().append(Messages.noActiveVote(player)));
            return;
        }
        if (!s.voted.add(player.getUniqueId())) {
            player.sendMessage(Messages.prefix().append(Messages.alreadyVoted(player)));
            return;
        }
        s.no++;
        sendProgress(world, s);
    }

    private void sendProgress(World world, Session s) {
        SchedulerBridge.runAtWorld(plugin, world, () -> {
            int totalPlayers = Math.max(0, world.getPlayers().size());
            for (Player p : world.getPlayers()) {
                p.sendMessage(Messages.progress(p, s.yes, s.no, totalPlayers));
            }
        });
    }

    private void checkThresholdAndMaybeSkip(World world, Session s) {
        int online = world.getPlayers().size();
        if (online <= 0) return;
        double neededPercent = plugin.getRequiredYesPercent() / 100.0;
        int neededYes = (int) Math.ceil(online * neededPercent);
        if (s.yes >= neededYes) {
            long blockMillis = plugin.getNoRainMillis();
            s.noRainUntilMillis = System.currentTimeMillis() + blockMillis;
            s.lastBlockedNotifyMillis = 0L;
            SchedulerBridge.runAtWorld(plugin, world, () -> {
                for (Player p : world.getPlayers()) {
                    p.sendMessage(Messages.skipReached(p));
                    p.sendMessage(Messages.noRainActivated(p, plugin.getNoRainMinutes()));
                }
                world.setThundering(false);
                world.setStorm(false);
                world.setWeatherDuration(0);
            });
            // Session zurücksetzen
            s.voteActive = false;
            s.voted.clear();
            s.yes = 0;
            s.no = 0;
        }
    }

    public boolean isNoRainActive(World world) {
        Session s = session(world);
        return System.currentTimeMillis() < s.noRainUntilMillis;
    }

    public long getNoRainRemainingMillis(World world) {
        Session s = session(world);
        return Math.max(0L, s.noRainUntilMillis - System.currentTimeMillis());
    }

    public void notifyRainBlocked(World world) {
        Session s = session(world);
        long now = System.currentTimeMillis();
        if (now - s.lastBlockedNotifyMillis < 10_000L) return; // Throttle 10s
        s.lastBlockedNotifyMillis = now;
        long remaining = getNoRainRemainingMillis(world);
        SchedulerBridge.runAtWorld(plugin, world, () -> {
            for (Player p : world.getPlayers()) {
                p.sendMessage(Messages.prefix().append(Messages.rainBlockedRemaining(p, remaining)));
            }
        });
    }
}
