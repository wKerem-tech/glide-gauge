package io.github.wkeremtech.glidegauge;

/** The sums behind the panel. */
public final class Flight {
    private Flight() {
    }

    /**
     * Gliding costs one point of durability a second and the wings stop working at one point. With Unbreaking a
     * point is only lost once in (level + 1) times.
     */
    public static int secondsLeft(int maxDamage, int damage, int unbreaking) {
        return Math.max(0, maxDamage - damage - 1) * (Math.max(0, unbreaking) + 1);
    }

    public static String clock(int seconds) {
        return seconds >= 3600 ? "%d:%02d:%02d".formatted(seconds / 3600, seconds / 60 % 60, seconds % 60)
                : "%d:%02d".formatted(seconds / 60, seconds % 60);
    }

    /** @param fall blocks per tick, negative when sinking */
    public static boolean pullUp(double height, double fall, double speed) {
        // Slow landings do not hurt.
        if (fall > -0.5 || speed < 0.6) return false;
        return height / -fall < 30;
    }
}
