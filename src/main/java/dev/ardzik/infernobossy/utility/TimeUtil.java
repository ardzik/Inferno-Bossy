package dev.ardzik.infernobossy.utility;

import java.util.concurrent.TimeUnit;

public final class TimeUtil {
    private TimeUtil() {}

    /**
     * Parsuje string czasu (np. "10s", "20t", "1m") na milisekundy.
     * @param timeString String do sparsowania.
     * @return Czas w milisekundach.
     */
    public static long parseTime(String timeString) {
        if (timeString == null || timeString.isEmpty()) {
            return 0;
        }
        try {
            char unit = timeString.charAt(timeString.length() - 1);
            long value = Long.parseLong(timeString.substring(0, timeString.length() - 1));
            return switch (Character.toLowerCase(unit)) {
                case 's' -> TimeUnit.SECONDS.toMillis(value);
                case 'm' -> TimeUnit.MINUTES.toMillis(value);
                case 'h' -> TimeUnit.HOURS.toMillis(value);
                case 't' -> value * 50; // 1 tick = 50 milisekund
                default -> 0;
            };
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}