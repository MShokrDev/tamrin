package com.tamrin.anim;

/**
 * The only drawing surface the figure renderer knows about.
 *
 * <p>Two implementations exist: {@code AndroidCanvas2D} wraps {@code android.graphics.Canvas}
 * inside the app, and the desktop {@code AwtCanvas2D} renders the exact same drawing calls to a
 * PNG so the animation can be inspected frame by frame outside the app. Because the drawing code
 * only ever talks to this interface, what is verified on the desktop is what ships on the phone.
 *
 * <p>All coordinates are in "unit space": a 100 x 100 box with y pointing down. Implementations
 * map that box onto the real surface.
 */
public interface Canvas2D {

    /** Draws a straight line segment. */
    void line(float x1, float y1, float x2, float y2, float width);

    /** Strokes a circle outline (used for the head and for joints). */
    void circle(float cx, float cy, float radius, float width);

    /** Fills a circle (used for joint dots and for the figure's hands/feet). */
    void dot(float cx, float cy, float radius);

    /**
     * Draws a line in the background colour, wider than the line that will sit on top of it.
     * Every bone is haloed this way so that a limb crossing another limb or the torso stays
     * readable instead of merging into one white shape.
     */
    void haloLine(float x1, float y1, float x2, float y2, float width);

    /**
     * Fills a disk with the background colour, so a stroked circle drawn on top of it hides
     * whatever was behind it. Used for the head, which must occlude the arms.
     */
    void haloDisk(float cx, float cy, float radius);

    /** Fills the whole surface with the app's background colour. */
    void clear();
}
