package com.tamrin.anim;

/**
 * The content box an animation is drawn inside, so a renderer can scale the figure to fill its
 * tile instead of keeping the rig's own margin.
 *
 * <p>Every figure is measured on its own: the box is the union of every joint (with the head
 * radius and stroke widths taken into account) and every prop, sampled at 24 points round the
 * cycle. Measuring each exercise separately is what makes a small movement fill its tile the way
 * the hand-made GIFs do.
 *
 * <p>{@link #figureBox(String)} returns {minX, minY, maxX, maxY} in unit space. A box is never
 * wider than the unit frame, and never narrower than {@link #MIN_SPAN}, so a movement with almost
 * no travel is not blown up past the rest of the catalog.
 */
public final class Viewport {

    /** Smallest box side, in unit space. Keeps small movements at a sane zoom. */
    public static final float MIN_SPAN = 74f;

    private static final float EDGE = 3f;

    private Viewport() {}

    /** Box for one animation. Returns null when the id is unknown. */
    public static float[] figureBox(String id) {
        ExerciseAnimation a = ExerciseAnimations.all().get(id);
        return a == null ? null : measure(a);
    }

    /** Box covering the whole catalog, for callers that draw several exercises side by side. */
    public static float[] figureBox() {
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (ExerciseAnimation a : ExerciseAnimations.all().values()) {
            float[] b = measure(a);
            minX = Math.min(minX, b[0]);
            minY = Math.min(minY, b[1]);
            maxX = Math.max(maxX, b[2]);
            maxY = Math.max(maxY, b[3]);
        }
        return new float[] {minX, minY, maxX, maxY};
    }

    /** Measures one animation: every joint over a full cycle, plus every prop. */
    private static float[] measure(ExerciseAnimation a) {
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        BoundsCanvas props = new BoundsCanvas();
        for (int i = 0; i < 24; i++) {
            Pose pose = a.poseAt(a.cycleSeconds * i / 24f);
            Skeleton s = Rig.skeleton(pose);
            if (a.behind != null) for (Prop p : a.behind) p.draw(props, s);
            if (a.front != null) for (Prop p : a.front) p.draw(props, s);
            for (Joint j : Joint.values()) {
                float x = s.x(j), y = s.y(j);
                float pad = j == Joint.HEAD ? Rig.HEAD_R : Rig.BONE_WIDTH * 0.5f;
                minX = Math.min(minX, x - pad);
                minY = Math.min(minY, y - pad);
                maxX = Math.max(maxX, x + pad);
                maxY = Math.max(maxY, y + pad);
            }
        }
        // Equipment that runs outside the unit frame is clipped by the view anyway, so it only
        // counts up to the frame edge and cannot shrink the figure. Joints always count in full,
        // so no limb is ever framed out.
        minX = Math.min(minX, Math.max(0f, props.minX));
        minY = Math.min(minY, Math.max(0f, props.minY));
        maxX = Math.max(maxX, Math.min(100f, props.maxX));
        maxY = Math.max(maxY, Math.min(100f, props.maxY));

        minX -= EDGE;
        minY -= EDGE;
        maxX += EDGE;
        maxY += EDGE;
        float span = Math.min(100f, Math.max(MIN_SPAN, Math.max(maxX - minX, maxY - minY)));
        float cx = (minX + maxX) * 0.5f;
        float cy = (minY + maxY) * 0.5f;
        // The box is centred on the content and may hang outside the unit frame: everything out
        // there is empty, and centring matters more than staying inside 0..100.
        return new float[] {cx - span * 0.5f, cy - span * 0.5f, cx + span * 0.5f, cy + span * 0.5f};
    }

    /** Measures every drawing call without drawing anything. */
    private static final class BoundsCanvas implements Canvas2D {
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;

        private void add(float x, float y) {
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            maxX = Math.max(maxX, x);
            maxY = Math.max(maxY, y);
        }

        @Override public void line(float x1, float y1, float x2, float y2, float width) {
            add(x1, y1);
            add(x2, y2);
        }

        @Override public void circle(float cx, float cy, float radius, float width) {
            add(cx - radius, cy - radius);
            add(cx + radius, cy + radius);
        }

        @Override public void dot(float cx, float cy, float radius) {
            add(cx - radius, cy - radius);
            add(cx + radius, cy + radius);
        }

        @Override public void haloLine(float x1, float y1, float x2, float y2, float width) {
            add(x1, y1);
            add(x2, y2);
        }

        @Override public void haloDisk(float cx, float cy, float radius) {
            add(cx - radius, cy - radius);
            add(cx + radius, cy + radius);
        }

        @Override public void clear() { }
    }
}
