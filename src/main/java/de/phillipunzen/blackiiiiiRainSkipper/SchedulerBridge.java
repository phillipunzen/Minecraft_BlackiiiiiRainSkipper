package de.phillipunzen.blackiiiiiRainSkipper;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.function.Consumer;

/**
 * Scheduler-Bridge für Paper und Folia (per Reflection, um ohne harte Abhängigkeit zu kompilieren).
 */
public final class SchedulerBridge {
    private SchedulerBridge() {}

    public static void runDelayedGlobal(Plugin plugin, long delayTicks, Runnable task) {
        Object globalScheduler = getGlobalRegionScheduler();
        if (globalScheduler != null) {
            // Folia: GlobalRegionScheduler#runDelayed(Plugin, long, Consumer)
            try {
                Method runDelayed = globalScheduler.getClass().getMethod("runDelayed", Plugin.class, long.class, Consumer.class);
                Consumer<Object> consumer = ignored -> task.run();
                runDelayed.invoke(globalScheduler, plugin, delayTicks, consumer);
                return;
            } catch (Throwable ignored) {}
        }
        // Fallback Paper: normaler Scheduler
        Bukkit.getScheduler().runTaskLater(plugin, task, delayTicks);
    }

    public static void runDelayedWorld(Plugin plugin, World world, long delayTicks, Runnable task) {
        Object regionScheduler = getRegionScheduler();
        if (regionScheduler != null && world != null) {
            try {
                // RegionScheduler#runDelayed(Plugin, World, long, Consumer)
                Method runDelayed = regionScheduler.getClass().getMethod("runDelayed", Plugin.class, World.class, long.class, Consumer.class);
                Consumer<Object> consumer = ignored -> task.run();
                runDelayed.invoke(regionScheduler, plugin, world, delayTicks, consumer);
                return;
            } catch (Throwable ignored) {}
        }
        runDelayedGlobal(plugin, delayTicks, task);
    }

    public static void runAtWorld(Plugin plugin, World world, Runnable task) {
        Object regionScheduler = getRegionScheduler();
        if (regionScheduler != null && world != null) {
            try {
                // RegionScheduler#run(Plugin, World, Consumer)
                Method run = regionScheduler.getClass().getMethod("run", Plugin.class, World.class, Consumer.class);
                Consumer<Object> consumer = ignored -> task.run();
                run.invoke(regionScheduler, plugin, world, consumer);
                return;
            } catch (Throwable ignored) {}
        }
        // Fallback: direkt (Paper Main-Thread)
        Bukkit.getScheduler().runTask(plugin, task);
    }

    private static Object getGlobalRegionScheduler() {
        try {
            Method m = Bukkit.class.getMethod("getGlobalRegionScheduler");
            return m.invoke(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object getRegionScheduler() {
        try {
            Method m = Bukkit.class.getMethod("getRegionScheduler");
            return m.invoke(null);
        } catch (Throwable ignored) {
            return null;
        }
    }
}

