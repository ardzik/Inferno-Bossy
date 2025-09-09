package dev.ardzik.infernobossy.utility;

import java.util.concurrent.ThreadLocalRandom;

public final class RandomUtil {

    private RandomUtil() {}

    /**
     * Zwraca losową liczbę z podanego zakresu w formacie "min-max" lub stałą liczbę.
     * @param range String w formacie "5-10" lub "5".
     * @return Losowa liczba całkowita z zakresu.
     */
    public static int getIntFromRange(String range) {
        if (range.contains("-")) {
            String[] parts = range.split("-");
            try {
                int min = Integer.parseInt(parts[0].trim());
                int max = Integer.parseInt(parts[1].trim());
                if (min > max) {
                    int temp = min;
                    min = max;
                    max = temp;
                }
                return ThreadLocalRandom.current().nextInt(min, max + 1);
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                return 1;
            }
        } else {
            try {
                return Integer.parseInt(range.trim());
            } catch (NumberFormatException e) {
                return 1;
            }
        }
    }
}