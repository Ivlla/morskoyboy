package org.acivllas.morskoyboy.network;

public final class RouletteWheel {
    private static final int[] NUMBERS = {1, 3, 1, 10, 1, 3, 1, 5, 1, 3, 1, 10, 1, 3, 1, 5, 1, 3, 1, 20, 1, 3, 1, 5};
    private static final int[] BETS = {1, 3, 5, 10, 20};
    public static final int POCKETS = NUMBERS.length;
    public static final int BET_COUNT = BETS.length;

    private RouletteWheel() {}

    public static int betNumber(int index) {
        return BETS[index];
    }

    public static double multiplier(int number) {
        return number == 1 ? 1.5 : number;
    }

    public static int number(int pocket) {
        return NUMBERS[pocket];
    }
}
