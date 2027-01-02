package me.x7.rune.player;

public class Recent {

    private static final int SETTLE_TICKS = 2;

    private double last;
    private double value;
    private int expected;
    private int ticksLeft;

    public Recent(double value) {
        last = value;
        this.value = value;
    }

    public void expect(double value) {
        expected++;
        this.value = value;
    }

    public void arrive() {
        expected--;
        ticksLeft = SETTLE_TICKS;
    }

    public void onTick() {
        if(expected > 0 || ticksLeft == 0) {
            return;
        }

        ticksLeft--;
        if(ticksLeft == 0) {
            last = value;
        }
    }

    public double getHighest() {
        return Math.max(last, value);
    }

    public double[] getAll() {
        return new double[] {last, value};
    }
}
