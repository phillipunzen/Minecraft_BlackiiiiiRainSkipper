package de.phillipunzen.blackiiiiiRainSkipper;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class BlackiiiiiRainSkipper extends JavaPlugin {

    private VoteManager voteManager;
    private final Set<String> targetWorldNames = new HashSet<>();
    private int voteDelaySeconds;
    private int requiredYesPercent;
    private int noRainMinutes;

    @Override
    public void onEnable() {
        // Config laden/erstellen
        saveDefaultConfig();
        reload();

        this.voteManager = new VoteManager(this);

        // Listener & Commands registrieren
        Bukkit.getPluginManager().registerEvents(new RainListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ThunderListener(this), this);
        BrsCommand cmd = new BrsCommand(this);
        getCommand("brs").setExecutor(cmd);
        getCommand("brs").setTabCompleter(cmd);
    }

    public void reload() {
        reloadConfig();
        targetWorldNames.clear();
        // Backwards-compat: einzelner String oder Liste
        String single = getConfig().getString("target-world", null);
        if (single != null && !single.isEmpty()) {
            targetWorldNames.add(single);
        }
        List<String> list = getConfig().getStringList("target-worlds");
        if (list != null) {
            for (String w : list) if (w != null && !w.isEmpty()) targetWorldNames.add(w);
        }
        if (targetWorldNames.isEmpty()) {
            targetWorldNames.add("world");
        }
        this.voteDelaySeconds = Math.max(0, getConfig().getInt("vote-delay-seconds", 5));
        this.requiredYesPercent = Math.min(100, Math.max(1, getConfig().getInt("required-yes-percent", 75)));
        this.noRainMinutes = Math.max(1, getConfig().getInt("no-rain-minutes", 30));
    }

    @Override
    public void onDisable() {
        // NOP
    }

    public VoteManager getVoteManager() {
        return voteManager;
    }

    public boolean isWorldEnabled(World world) {
        return world != null && targetWorldNames.stream().anyMatch(n -> n.equalsIgnoreCase(world.getName()));
    }

    public Set<String> getTargetWorldNames() {
        return new HashSet<>(targetWorldNames);
    }

    public int getVoteDelaySeconds() {
        return voteDelaySeconds;
    }

    public int getRequiredYesPercent() {
        return requiredYesPercent;
    }

    public int getNoRainMinutes() {
        return noRainMinutes;
    }

    public long getNoRainMillis() {
        return noRainMinutes * 60L * 1000L;
    }
}
