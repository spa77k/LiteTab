package dev.spa.litetab;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FrameCyclerTest {

    @Test
    void advancesThroughFramesAndWrapsAround() {
        FrameCycler cycler = new FrameCycler(3);
        assertEquals(0, cycler.index());
        assertEquals(1, cycler.advance());
        assertEquals(2, cycler.advance());
        assertEquals(0, cycler.advance());
        assertEquals(1, cycler.advance());
    }

    @Test
    void staysOnTheOnlyFrame() {
        FrameCycler cycler = new FrameCycler(1);
        assertEquals(0, cycler.advance());
        assertEquals(0, cycler.advance());
    }

    @Test
    void treatsEmptyOrNegativeFrameCountAsOneFrame() {
        FrameCycler empty = new FrameCycler(0);
        assertEquals(1, empty.frameCount());
        assertEquals(0, empty.advance());

        FrameCycler negative = new FrameCycler(-4);
        assertEquals(1, negative.frameCount());
        assertEquals(0, negative.advance());
    }

    @Test
    void resetReturnsToTheFirstFrame() {
        FrameCycler cycler = new FrameCycler(4);
        cycler.advance();
        cycler.advance();
        cycler.reset();
        assertEquals(0, cycler.index());
    }

    @Test
    void staticNextWrapsAndHandlesSingleFrame() {
        assertEquals(1, FrameCycler.next(0, 3));
        assertEquals(0, FrameCycler.next(2, 3));
        assertEquals(0, FrameCycler.next(0, 1));
        assertEquals(0, FrameCycler.next(0, 0));
    }
}
