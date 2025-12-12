package de.phillipunzen.blackiiiiiRainSkipper;

import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.weather.ThunderChangeEvent;

public class ThunderListener implements Listener {
    private final BlackiiiiiRainSkipper plugin;

    public ThunderListener(BlackiiiiiRainSkipper plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onThunderChange(ThunderChangeEvent event) {
        World world = event.getWorld();
        if (!plugin.isWorldEnabled(world)) return;

        // toThunderState == true -> Gewitter/Thunder startet
        if (event.toThunderState()) {
            if (plugin.getVoteManager().isNoRainActive(world)) {
                event.setCancelled(true);
                World w = world;
                SchedulerBridge.runAtWorld(plugin, w, () -> {
                    w.setThundering(false);
                    w.setStorm(false);
                    w.setWeatherDuration(0);
                });
                plugin.getVoteManager().notifyRainBlocked(world);
            }
        }
        // Wenn Thunder endet, machen wir nichts; das Wetter-Ende wird über WeatherChangeEvent behandelt.
    }
}
