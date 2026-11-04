package dev.spa.litetab;

/**
 * Advances through a fixed number of animation frames and wraps around.
 */
public final class FrameCycler {

    private int frameCount;
    private int index;

    public FrameCycler(int frameCount) {
        this.frameCount = Math.max(1, frameCount);
    }

    public int frameCount() {
        return frameCount;
    }

    public int index() {
        return index;
    }

    /**
     * Advances one frame and returns the new index.
     *
     * @return the wrapped frame index
     */
    public int advance() {
        index = next(index, frameCount);
        return index;
    }

    public void reset() {
        index = 0;
    }

    /**
     * Changes the number of frames, for example after a configuration reload, and rewinds.
     *
     * @param frameCount new number of frames, at least one
     */
    public void reset(int frameCount) {
        this.frameCount = Math.max(1, frameCount);
        this.index = 0;
    }

    /**
     * Returns the next frame index, wrapping to zero after the last frame.
     *
     * @param current current index
     * @param count number of frames, at least one
     * @return the wrapped next index
     */
    public static int next(int current, int count) {
        if (count <= 1) {
            return 0;
        }
        return Math.floorMod(current + 1, count);
    }
}
