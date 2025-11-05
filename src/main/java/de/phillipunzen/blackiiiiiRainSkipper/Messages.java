package de.phillipunzen.blackiiiiiRainSkipper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

import java.util.Locale;

public final class Messages {
    private Messages() {}

    private static boolean de(Player p) {
        try {
            Locale l = p.locale();
            return l.getLanguage().equalsIgnoreCase("de");
        } catch (Throwable ignored) {}
        // Fallback: Englisch
        return false;
    }

    public static Component prefix() {
        return Component.text("[BRS] ", NamedTextColor.AQUA);
    }

    public static Component voteHeader(Player p, boolean manual) {
        if (de(p)) return Component.text(manual ? "Umfrage gestartet von einem Admin." : "Es hat begonnen zu regnen.", NamedTextColor.AQUA);
        return Component.text(manual ? "Vote started by an admin." : "It started raining.", NamedTextColor.AQUA);
    }

    public static Component voteQuestion(Player p) {
        if (de(p)) return Component.text("Regen in dieser Welt überspringen?", NamedTextColor.WHITE);
        return Component.text("Skip the rain in this world?", NamedTextColor.WHITE);
    }

    public static Component hoverYes(Player p) {
        if (de(p)) return Component.text("Ja stimmen", NamedTextColor.GREEN);
        return Component.text("Vote yes", NamedTextColor.GREEN);
    }

    public static Component hoverNo(Player p) {
        if (de(p)) return Component.text("Nein stimmen", NamedTextColor.RED);
        return Component.text("Vote no", NamedTextColor.RED);
    }

    public static Component voteHintSlash(Player p) {
        if (de(p)) return Component.text("(Du kannst auch /brs yes oder /brs no eingeben)", NamedTextColor.GRAY);
        return Component.text("(You can also type /brs yes or /brs no)", NamedTextColor.GRAY);
    }

    public static Component worldNotEnabled(Player p) {
        if (de(p)) return Component.text("Diese Welt ist nicht in der Konfiguration aktiviert.", NamedTextColor.RED);
        return Component.text("This world is not enabled in the config.", NamedTextColor.RED);
    }

    public static Component notRaining(Player p) {
        if (de(p)) return Component.text("Es regnet nicht.", NamedTextColor.RED);
        return Component.text("It's not raining.", NamedTextColor.RED);
    }

    public static Component noActiveVote(Player p) {
        if (de(p)) return Component.text("Aktuell läuft keine Umfrage.", NamedTextColor.RED);
        return Component.text("No vote is running right now.", NamedTextColor.RED);
    }

    public static Component alreadyVoted(Player p) {
        if (de(p)) return Component.text("Du hast in diesem Regen bereits abgestimmt.", NamedTextColor.YELLOW);
        return Component.text("You've already voted for this rain.", NamedTextColor.YELLOW);
    }

    public static Component progress(Player p, int yes, int no, int online) {
        if (de(p)) return Component.text(String.format("Aktueller Stand: %d Ja / %d Nein (online: %d)", yes, no, online), NamedTextColor.GRAY);
        return Component.text(String.format("Current: %d yes / %d no (online: %d)", yes, no, online), NamedTextColor.GRAY);
    }

    public static Component skipReached(Player p) {
        if (de(p)) return Component.text("Schwelle erreicht: Regen wird übersprungen.", NamedTextColor.GREEN);
        return Component.text("Threshold reached: Skipping rain.", NamedTextColor.GREEN);
    }

    public static Component noPermission(Player p) {
        if (de(p)) return Component.text("Dazu hast du keine Berechtigung.", NamedTextColor.RED);
        return Component.text("You don't have permission.", NamedTextColor.RED);
    }

    public static Component voteStarted(Player p) {
        if (de(p)) return Component.text("Umfrage gestartet.", NamedTextColor.GREEN);
        return Component.text("Vote started.", NamedTextColor.GREEN);
    }

    public static Component voteAlreadyRunning(Player p) {
        if (de(p)) return Component.text("Es läuft bereits eine Umfrage für diesen Regen.", NamedTextColor.YELLOW);
        return Component.text("A vote is already running for this rain.", NamedTextColor.YELLOW);
    }

    public static Component reloadDone(Player p) {
        if (de(p)) return Component.text("Config neu geladen.", NamedTextColor.GREEN);
        return Component.text("Config reloaded.", NamedTextColor.GREEN);
    }

    public static Component noRainActivated(Player p, int minutes) {
        if (de(p)) return Component.text("Regen wurde für " + minutes + " Minuten deaktiviert.", NamedTextColor.GREEN);
        return Component.text("Rain has been disabled for " + minutes + " minutes.", NamedTextColor.GREEN);
    }

    public static Component rainBlockedRemaining(Player p, long remainingMillis) {
        long totalSec = Math.max(0L, remainingMillis / 1000L);
        long min = totalSec / 60L;
        long sec = totalSec % 60L;
        String time = String.format("%d:%02d", min, sec);
        if (de(p)) return Component.text("Regen ist aktuell deaktiviert. Verbleibend: " + time + " Minuten.", NamedTextColor.YELLOW);
        return Component.text("Rain is currently disabled. Remaining: " + time + ".", NamedTextColor.YELLOW);
    }
}
