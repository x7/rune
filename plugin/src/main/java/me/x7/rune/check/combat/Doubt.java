package me.x7.rune.check.combat;

class Doubt {

    private static final int PAUSE = 10;
    private static final int FORGET_AFTER = 1200;
    private static final int GOOD_HITS = 5;
    private static final int MOST_HITS = 20;

    private boolean isOpen;
    private int first;
    private int last;
    private int good;
    private int bad;

    boolean confirm(int tick) {
        if(!isOpen || tick - last > FORGET_AFTER) {
            isOpen = true;
            first = tick;
            bad = 0;
        }

        last = tick;
        good = 0;
        bad++;

        return tick - first >= PAUSE || bad > MOST_HITS;
    }

    void ease() {
        good++;
        if(good >= GOOD_HITS) {
            isOpen = false;
        }
    }
}
