package com.tamrin.anim;

/**
 * A piece of equipment drawn around the figure, in the same unit space.
 *
 * <p>Props are declarative and shared by every exercise: a cable stack is a {@link #rect} plus a
 * {@link #pulley}, a cable is {@link #cable} from the pulley to a joint so it stretches and
 * shortens as the limb moves, and a handle is {@link #handle} pinned to the wrist. Nothing about
 * the equipment is hand-drawn per exercise, so all 60 animations use the same vocabulary.
 */
public abstract class Prop {

    /** Drawn behind the figure (frames, benches, stacks, platforms). */
    public abstract void draw(Canvas2D c, Skeleton s);

    /** Line weight multiplier relative to the figure's bone width. */
    float weight() { return 0.8f; }

    public static Prop line(final float x1, final float y1, final float x2, final float y2) {
        return new Prop() {
            @Override public void draw(Canvas2D c, Skeleton s) {
                c.line(x1, y1, x2, y2, Rig.BONE_WIDTH * weight());
            }
        };
    }

    /** A polyline through x0,y0,x1,y1,... */
    public static Prop poly(final float... pts) {
        return new Prop() {
            @Override public void draw(Canvas2D c, Skeleton s) {
                for (int i = 0; i + 3 < pts.length; i += 2) {
                    c.line(pts[i], pts[i + 1], pts[i + 2], pts[i + 3], Rig.BONE_WIDTH * weight());
                }
            }
        };
    }

    public static Prop rect(final float x, final float y, final float w, final float h) {
        return new Prop() {
            @Override public void draw(Canvas2D c, Skeleton s) {
                float lw = Rig.BONE_WIDTH * weight();
                c.line(x, y, x + w, y, lw);
                c.line(x + w, y, x + w, y + h, lw);
                c.line(x + w, y + h, x, y + h, lw);
                c.line(x, y + h, x, y, lw);
            }
        };
    }

    public static Prop circle(final float cx, final float cy, final float r) {
        return new Prop() {
            @Override public void draw(Canvas2D c, Skeleton s) {
                c.circle(cx, cy, r, Rig.BONE_WIDTH * weight());
            }
        };
    }

    /** A cable running from a fixed pulley point to a joint on the body. */
    public static Prop cable(final float fromX, final float fromY, final Joint to) {
        return new Prop() {
            @Override public void draw(Canvas2D c, Skeleton s) {
                c.line(fromX, fromY, s.x(to), s.y(to), Rig.BONE_WIDTH * 0.7f);
            }
        };
    }

    /** A pulley: a small ring at the cable's anchor, so the machine reads as a cable machine. */
    public static Prop pulley(final float cx, final float cy) {
        return new Prop() {
            @Override public void draw(Canvas2D c, Skeleton s) {
                c.circle(cx, cy, 2.2f, Rig.BONE_WIDTH * 0.7f);
            }
        };
    }

    /** A handle or bar held at a joint, drawn along {@code barAngle} (0 = horizontal). */
    public static Prop handle(final Joint at, final float halfLength, final float barAngle) {
        return new Prop() {
            @Override public void draw(Canvas2D c, Skeleton s) {
                float dx = Rig.dirX(barAngle) * halfLength;
                float dy = Rig.dirY(barAngle) * halfLength;
                float x = s.x(at), y = s.y(at);
                c.line(x - dx, y - dy, x + dx, y + dy, Rig.BONE_WIDTH * 0.9f);
            }
        };
    }

    /**
     * A bar through a joint, square to the bone that ends there. Used for a leg-press platform,
     * which has to stay perpendicular to the shin as the knee straightens.
     */
    public static Prop barThrough(final Joint at, final Joint from, final float halfLength) {
        return new Prop() {
            @Override public void draw(Canvas2D c, Skeleton s) {
                float ax = s.x(at), ay = s.y(at);
                float dx = ax - s.x(from), dy = ay - s.y(from);
                float len = (float) Math.hypot(dx, dy);
                if (len < 0.001f) return;
                float nx = -dy / len * halfLength, ny = dx / len * halfLength;
                c.line(ax - nx, ay - ny, ax + nx, ay + ny, Rig.BONE_WIDTH * 0.9f);
            }
        };
    }

    /**
     * A horizontal bar with thickness: two parallel lines. A single line reads as a wire, which is
     * wrong for a chin-up bar the figure is holding.
     */
    public static Prop thickBar(final float x1, final float x2, final float y) {
        return new Prop() {
            @Override public void draw(Canvas2D c, Skeleton s) {
                float half = Rig.BONE_WIDTH * 0.5f;
                float w = Rig.BONE_WIDTH * weight();
                c.line(x1, y - half, x2, y - half, w);
                c.line(x1, y + half, x2, y + half, w);
            }
        };
    }

    /** A line between two joints, so a band or cable follows both ends as they move. */
    public static Prop between(final Joint a, final Joint b) {
        return new Prop() {
            @Override public void draw(Canvas2D c, Skeleton s) {
                c.line(s.x(a), s.y(a), s.x(b), s.y(b), Rig.BONE_WIDTH * weight());
            }
        };
    }

    /** A fist around a joint, so a hand holding a bar reads as gripping rather than touching. */
    public static Prop fist(final Joint at, final float radius) {
        return new Prop() {
            @Override public void draw(Canvas2D c, Skeleton s) {
                c.dot(s.x(at), s.y(at), radius);
            }
        };
    }

    /**
     * A cable weight stack: a column with a few plate lines, so the equipment reads as a machine
     * rather than a bare pole.
     */
    public static Prop weightStack(final float x, final float yTop, final float yBottom,
                                   final float width) {
        return new Prop() {
            @Override public void draw(Canvas2D c, Skeleton s) {
                float lw = Rig.BONE_WIDTH * weight();
                float l = x - width / 2f, r = x + width / 2f;
                c.line(l, yTop, l, yBottom, lw);
                c.line(r, yTop, r, yBottom, lw);
                c.line(l, yBottom, r, yBottom, lw);
                c.line(l, yTop, r, yTop, lw);
                int plates = 2;
                for (int i = 1; i <= plates; i++) {
                    float y = yTop + (yBottom - yTop) * i / (float) (plates + 1);
                    c.line(l, y, r, y, lw * 0.8f);
                }
            }
        };
    }

    /** A floor or machine base line, to anchor the figure. */
    public static Prop floor(final float x0, final float x1, final float y) {
        return line(x0, y, x1, y);
    }
}
