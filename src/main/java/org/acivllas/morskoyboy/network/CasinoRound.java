package org.acivllas.morskoyboy.network;

import java.util.function.IntUnaryOperator;

record CasinoRound(int first, int second, int third, double multiplier) {
    static CasinoRound slots(IntUnaryOperator nextInt) {
        int roll = nextInt.applyAsInt(200);
        // Winning buckets: 1%, 2%, 5%, 12%, then an 8% stake refund.
        int[] thresholds = {2, 6, 16, 40, 56};
        for (int symbol = 0; symbol < thresholds.length; symbol++) {
            if (roll < thresholds[symbol]) return new CasinoRound(symbol, symbol, symbol, 5 - symbol);
        }
        int first = nextInt.applyAsInt(5);
        int second = nextInt.applyAsInt(5);
        int third = first == second ? (second + 1 + nextInt.applyAsInt(4)) % 5 : nextInt.applyAsInt(5);
        return new CasinoRound(first, second, third, 0);
    }

    static CasinoRound roulette(IntUnaryOperator nextInt, int betNumber) {
        int pocket = nextInt.applyAsInt(RouletteWheel.POCKETS);
        if (RouletteWheel.number(pocket) == betNumber && nextInt.applyAsInt(10) == 0) {
            // Redistribute the removed tenth uniformly among the other pockets.
            do {
                pocket = nextInt.applyAsInt(RouletteWheel.POCKETS);
            } while (RouletteWheel.number(pocket) == betNumber);
        }
        int number = RouletteWheel.number(pocket);
        return new CasinoRound(number, pocket, 0, number == betNumber ? RouletteWheel.multiplier(number) : 0);
    }
}
