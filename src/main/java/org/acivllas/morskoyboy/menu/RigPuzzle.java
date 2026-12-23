package org.acivllas.morskoyboy.menu;

import java.util.ArrayDeque;
import java.util.Random;

/** Pipe ports are N=1, E=2, S=4, W=8. Both outside ports face row one. */
public final class RigPuzzle {
    public static final int SIZE = 4, START = SIZE, END = 2 * SIZE - 1;
    public static final int[] PORT = {1, 2, 4, 8};
    private static final int[] DX = {0, 1, 0, -1}, DY = {-1, 0, 1, 0};

    public static int rotate(int mask) { return ((mask << 1) & 15) | (mask >> 3); }

    public static int[] wires(Random random) {
        int[] contacts = {0, 1, 2, 3, 4};
        for (int i = contacts.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int swap = contacts[i];
            contacts[i] = contacts[j];
            contacts[j] = swap;
        }
        return contacts;
    }

    public static int[] pipes(Random random) {
        int[] board = new int[SIZE * SIZE];
        int row = START / SIZE;
        for (int x = 0; x < SIZE; x++) {
            int exit = x == SIZE - 1 ? END / SIZE : random.nextInt(SIZE);
            board[row * SIZE + x] |= 8;
            while (row != exit) {
                int step = Integer.signum(exit - row);
                board[row * SIZE + x] |= step > 0 ? 4 : 1;
                row += step;
                board[row * SIZE + x] |= step > 0 ? 1 : 4;
            }
            board[row * SIZE + x] |= 2;
        }
        for (int i = 0; i < board.length; i++) {
            if (board[i] == 0) board[i] = random.nextBoolean() ? 7 : 3;
            else if (random.nextInt(4) == 0) board[i] |= PORT[random.nextInt(4)];
            int turns = random.nextInt(4);
            while (turns-- > 0) board[i] = rotate(board[i]);
        }
        while ((board[START] & 8) != 0) board[START] = rotate(board[START]);
        return board;
    }

    public static boolean connected(int[] board) {
        if ((board[START] & 8) == 0 || (board[END] & 2) == 0) return false;
        boolean[] seen = new boolean[board.length];
        var queue = new ArrayDeque<Integer>();
        queue.add(START);
        seen[START] = true;
        while (!queue.isEmpty()) {
            int i = queue.removeFirst();
            if (i == END) return true;
            for (int d = 0; d < 4; d++) {
                int x = i % SIZE + DX[d], y = i / SIZE + DY[d];
                if (x < 0 || x >= SIZE || y < 0 || y >= SIZE || (board[i] & PORT[d]) == 0) continue;
                int j = y * SIZE + x;
                if (!seen[j] && (board[j] & PORT[(d + 2) % 4]) != 0) {
                    seen[j] = true;
                    queue.addLast(j);
                }
            }
        }
        return false;
    }
}
