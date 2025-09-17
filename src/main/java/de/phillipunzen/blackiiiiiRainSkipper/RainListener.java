package de.phillipunzen.blackiiiiiRainSkipper;

import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.weather.WeatherChangeEvent;

public class RainListener implements Listener {
    private final BlackiiiiiRainSkipper plugin;

    public RainListener(BlackiiiiiRainSkipper plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onWeatherChange(WeatherChangeEvent event) {
        World world = event.getWorld();
        if (!plugin.isWorldEnabled(world)) return;

        // toWeatherState == true -> Regen startet
        if (event.toWeatherState()) {
            plugin.getVoteManager().onRainStarted(world);
            int delayTicks = plugin.getVoteDelaySeconds() * 20;
            SchedulerBridge.runDelayedWorld(plugin, world, delayTicks, () -> {
                World w = world;
                if (w != null && w.hasStorm()) {
                    plugin.getVoteManager().startVoteIfNotRunning(w, false);
                }
            });
        } else {
            // Regen endet
            plugin.getVoteManager().onRainStopped(world);
        }
    }
}
