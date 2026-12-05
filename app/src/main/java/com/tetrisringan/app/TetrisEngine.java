package com.tetrisringan.app;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/** Pure Java game rules. No browser, network or Android dependencies. */
public final class TetrisEngine {
    public static final String[] NAMES = {"I", "J", "L", "O", "S", "T", "Z"};
    private static final int[][] SHAPES = {
        {0,1, 1,1, 2,1, 3,1}, {0,0, 0,1, 1,1, 2,1},
        {2,0, 0,1, 1,1, 2,1}, {1,0, 2,0, 1,1, 2,1},
        {1,0, 2,0, 0,1, 1,1}, {1,0, 0,1, 1,1, 2,1},
        {0,0, 1,0, 1,1, 2,1}
    };
    public final int[][] board = new int[20][10];
    private final ArrayDeque<Integer> queue = new ArrayDeque<>();
    private final Random random = new Random();
    public int type, rotation, x, y, hold = -1, score, lines;
    public boolean started, paused, over, held;
    public long elapsed;

    private void fill() {
        while (queue.size() < 8) {
            ArrayList<Integer> bag = new ArrayList<>();
            for (int i = 0; i < 7; i++) bag.add(i);
            Collections.shuffle(bag, random);
            queue.addAll(bag);
        }
    }
    public int next() { fill(); return queue.peekFirst(); }
    public int level() { return lines / 10 + 1; }
    public long interval() { return Math.max(90, 850 - (level() - 1) * 65); }
    public boolean active() { return started && !paused && !over; }
    public void start() {
        for (int[] row : board) java.util.Arrays.fill(row, 0);
        queue.clear(); score = 0; lines = 0; elapsed = 0;
        hold = -1; held = false; paused = false; over = false; started = true;
        fill(); spawn();
    }
    public static int[] cells(int type, int rotation) {
        int[] result = SHAPES[type].clone();
        if (type == 3) return result;
        int size = type == 0 ? 4 : 3;
        for (int r = 0; r < (rotation & 3); r++) {
            for (int i = 0; i < 8; i += 2) {
                int oldX = result[i];
                result[i] = size - 1 - result[i + 1];
                result[i + 1] = oldX;
            }
        }
        return result;
    }
    public boolean fits(int t, int r, int px, int py) {
        int[] c = cells(t, r);
        for (int i = 0; i < 8; i += 2) {
            int bx = px + c[i], by = py + c[i + 1];
            if (bx < 0 || bx >= 10 || by >= 20) return false;
            if (by >= 0 && board[by][bx] != 0) return false;
        }
        return true;
    }
    private void spawn() {
        fill(); type = queue.removeFirst(); x = 3; y = 0; rotation = 0; held = false;
        if (!fits(type, rotation, x, y)) over = true;
    }
    public boolean move(int dx) {
        if (active() && fits(type, rotation, x + dx, y)) { x += dx; return true; }
        return false;
    }
    public void rotate() {
        if (!active()) return;
        int r = (rotation + 1) & 3;
        int[][] kicks = {{0,0}, {-1,0}, {1,0}, {-2,0}, {2,0}, {0,-1}, {0,-2}};
        for (int[] kick : kicks) {
            if (fits(type, r, x + kick[0], y + kick[1])) {
                rotation = r; x += kick[0]; y += kick[1]; return;
            }
        }
    }
    public void down(boolean manual) {
        if (!active()) return;
        if (fits(type, rotation, x, y + 1)) { y++; if (manual) score++; }
        else lock();
    }
    public int ghostY() {
        int gy = y;
        while (fits(type, rotation, x, gy + 1)) gy++;
        return gy;
    }
    public void drop() {
        if (!active()) return;
        int target = ghostY(); score += (target - y) * 2; y = target; lock();
    }
    public void swapHold() {
        if (!active() || held) return;
        int old = type;
        if (hold == -1) spawn();
        else { type = hold; x = 3; y = 0; rotation = 0; }
        hold = old; held = true;
        if (!fits(type, rotation, x, y)) over = true;
    }
    private void lock() {
        int[] c = cells(type, rotation);
        for (int i = 0; i < 8; i += 2) {
            int by = y + c[i + 1];
            if (by < 0) { over = true; return; }
            board[by][x + c[i]] = type + 1;
        }
        int cleared = 0;
        for (int row = 19; row >= 0; row--) {
            boolean full = true;
            for (int col = 0; col < 10; col++) if (board[row][col] == 0) full = false;
            if (full) {
                for (int up = row; up > 0; up--) System.arraycopy(board[up - 1], 0, board[up], 0, 10);
                java.util.Arrays.fill(board[0], 0); cleared++; row++;
            }
        }
        score += new int[]{0,100,300,500,800}[cleared] * level();
        lines += cleared;
        spawn();
    }
}
