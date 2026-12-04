package org.acivllas.morskoyboy.network;

import java.util.function.IntUnaryOperator;

record CasinoRound(int first, int second, int third, int multiplier) {
    static CasinoRound slots(IntUnaryOperator nextInt) {
        int roll = nextInt.applyAsInt(200);
        // Winning buckets: 0.5%, 1%, 2.5%, 6%, then an 8% stake refund.
        int[] thresholds = {1, 3, 8, 20, 36};
        for (int symbol = 0; symbol < thresholds.length; symbol++) {
            if (roll < thresholds[symbol]) return new CasinoRound(symbol, symbol, symbol, 5 - symbol);
        }
        int first = nextInt.applyAsInt(5);
        int second = nextInt.applyAsInt(5);
        int third = first == second ? (second + 1 + nextInt.applyAsInt(4)) % 5 : nextInt.applyAsInt(5);
        return new CasinoRound(first, second, third, 0);
    }

    static CasinoRound roulette(IntUnaryOperator nextInt, int dozen) {
        int number = nextInt.applyAsInt(37);
        boolean won = number > 0 && (number - 1) / 12 == dozen;
        return new CasinoRound(number, 0, 0, won ? 3 : 0);
    }
}
