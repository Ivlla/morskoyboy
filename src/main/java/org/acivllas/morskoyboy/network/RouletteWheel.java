package org.acivllas.morskoyboy.network;

public final class RouletteWheel {
    private static final int[] NUMBERS = {0, 32, 15, 19, 4, 21, 2, 25, 17, 34, 6, 27, 13,
            36, 11, 30, 8, 23, 10, 5, 24, 16, 33, 1, 20, 14, 31, 9, 22, 18, 29, 7, 28, 12, 35, 3, 26};
    public static final int POCKETS = NUMBERS.length;

    public enum Color {
        BLACK(2), WHITE(2), GREEN(36);

        public final int multiplier;
        Color(int multiplier) {
            this.multiplier = multiplier;
        }
    }

    private RouletteWheel() {}

    public static int number(int pocket) {
        return NUMBERS[pocket];
    }

    public static Color color(int pocket) {
        if (pocket == 0) return Color.GREEN;
        return pocket % 2 == 0 ? Color.BLACK : Color.WHITE;
    }
}
