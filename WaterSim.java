package ru.shabanin.realwater;

import java.util.ArrayDeque;
import java.util.HashSet;

/** Физика воды с сохранением объёма: в блоке от 0 до 8 частей. Не зависит от Minecraft. */
public final class WaterSim {
    public static final int FULL = 8;
    public static final int BLOCKED = -1;
    private static final int RANGE = 5;
    private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    public interface Grid {
        int get(int x, int y, int z);
        void set(int x, int y, int z, int amount);
    }

    /** Один шаг для клетки. rotation меняет порядок сторон, чтобы вода не тянулась в одну сторону. */
    public static void step(Grid g, int x, int y, int z, int rotation) {
        int amount = g.get(x, y, z);
        if (amount <= 0) return;

        int below = g.get(x, y - 1, z);
        if (below >= 0 && below < FULL) {
            int moved = Math.min(amount, FULL - below);
            g.set(x, y - 1, z, below + moved);
            amount -= moved;
            g.set(x, y, z, amount);
            if (amount == 0) return;
        }

        // Выравнивание с соседями
        while (true) {
            int best = -1, bestAmount = amount - 1;
            for (int i = 0; i < 4; i++) {
                int[] d = SIDES[Math.floorMod(i + rotation, 4)];
                int n = g.get(x + d[0], y, z + d[1]);
                if (n >= 0 && n < bestAmount) {
                    best = Math.floorMod(i + rotation, 4);
                    bestAmount = n;
                }
            }
            if (best < 0) break;
            int nx = x + SIDES[best][0], nz = z + SIDES[best][1];
            g.set(nx, y, nz, bestAmount + 1);
            g.set(x, y, z, --amount);
        }

        flowFar(g, x, y, z, amount, rotation);
    }

    /** Ищет поблизости обрыв или место заметно ниже, чтобы не оставались ступеньки и лужи на краю. */
    private static void flowFar(Grid g, int x, int y, int z, int amount, int rotation) {
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        HashSet<Long> seen = new HashSet<>();
        queue.add(new int[]{x, z, 0});
        seen.add(key(x, z));
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            if (c[2] >= RANGE) continue;
            for (int i = 0; i < 4; i++) {
                int[] d = SIDES[Math.floorMod(i + rotation, 4)];
                int nx = c[0] + d[0], nz = c[1] + d[1];
                if (!seen.add(key(nx, nz))) continue;
                int n = g.get(nx, y, nz);
                if (n < 0) continue;
                int under = g.get(nx, y - 1, nz);
                if (n == 0 && under >= 0 && under < FULL) {
                    g.set(nx, y, nz, amount);
                    g.set(x, y, z, 0);
                    return;
                }
                if (n <= amount - 2) {
                    g.set(nx, y, nz, n + 1);
                    g.set(x, y, z, amount - 1);
                    return;
                }
                queue.add(new int[]{nx, nz, c[2] + 1});
            }
        }
    }

    private static long key(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }
}
