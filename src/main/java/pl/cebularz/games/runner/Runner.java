package pl.cebularz.games.runner;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

/** A cat runs to the right and jumps over boxes. Sixty equal steps in a second, so the game does not depend on the speed of the screen. */
public final class Runner {
    public static final int CAT_X = 40, CAT_W = 22, CAT_H = 16;
    private static final double GRAVITY = 0.42, JUMP = 6.6;

    public record Box(double x, int w, int h) { Box move(double dx) { return new Box(x - dx, w, h); } }

    private final Random random;
    private final Deque<Box> boxes = new ArrayDeque<>();
    private double height, speedUp, speed = 2.4, gap = 180;
    private long steps, jumped;
    private boolean over;

    public Runner(Random random) { this.random = random; }

    public void jump() { if (height == 0 && !over) speedUp = JUMP; }

    public void step(int width) {
        if (over) return;
        steps++;
        speed = Math.min(5.2, 2.4 + steps / 2400.0);
        height = Math.max(0, height + speedUp);
        speedUp = height == 0 ? 0 : speedUp - GRAVITY;
        gap -= speed;
        if (gap <= 0) {
            boxes.add(new Box(width + 10, 10 + random.nextInt(3) * 7, 10 + random.nextInt(3) * 6));
            gap = airTime() * speed + 60 + random.nextInt(120);
        }
        int n = boxes.size();
        for (int i = 0; i < n; i++) {
            Box b = boxes.poll().move(speed);
            if (b.x + b.w < 0) jumped++; else boxes.add(b);
        }
        for (Box b : boxes)
            if (b.x < CAT_X + CAT_W - 4 && b.x + b.w > CAT_X + 4 && height < b.h) over = true;
    }

    /** Steps from the jump to the ground: the height after n steps is n * JUMP - GRAVITY * n * (n - 1) / 2. */
    static double airTime() { return 2 * JUMP / GRAVITY + 1; }

    /** A simple player: jumps at the last moment when the highest part of the jump is over the box. */
    public boolean shouldJump() {
        if (height > 0) return false;
        for (Box b : boxes) {
            double middle = b.x + b.w / 2.0 - (CAT_X + CAT_W / 2.0);
            if (middle > 0 && middle <= speed * airTime() / 2) return true;
        }
        return false;
    }

    public Iterable<Box> boxes() { return boxes; }
    public double height() { return height; }
    public long steps() { return steps; }
    public long jumped() { return jumped; }
    public double speed() { return speed; }
    public boolean over() { return over; }
}
