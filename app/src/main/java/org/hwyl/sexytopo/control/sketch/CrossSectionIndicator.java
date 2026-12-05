package org.hwyl.sexytopo.control.sketch;

import org.hwyl.sexytopo.control.geometry.Space2DUtils;

/**
 * The little mark drawn over a station to show that it has a cross-section: a line representing the
 * plane of the section seen edge-on, with a flag showing which way the section faces. Given the
 * section's reach, the line runs to it, with a tick at each end of the drawing and of a scan. This
 * holds only the geometry, in view coordinates, so that it can be worked out and tested without a
 * canvas.
 */
public final class CrossSectionIndicator {

    private static final float ARROW_LENGTH_FRACTION = 0.4f;
    private static final float ARROW_INNER_OFFSET_FRACTION = 0.05f;
    private static final float TICK_HALF_LENGTH_FRACTION = 0.1f;

    // Angles on the elevation for atAngle, where the page is read like a compass rose: 0 is up
    private static final float FACING_RIGHT = 90f;
    private static final float FACING_DOWN = 180f;

    private static final float[] NO_MARKS = new float[0];

    private final float startX;
    private final float startY;
    private final float endX;
    private final float endY;

    // innerX, innerY, outerX, outerY, tipX, tipY
    private final float[] arrowhead;

    // startX, startY, endX, endY for each tick
    private final float[] ticks;

    private CrossSectionIndicator(
            float startX, float startY, float endX, float endY, float[] arrowhead, float[] ticks) {
        this.startX = startX;
        this.startY = startY;
        this.endX = endX;
        this.endY = endY;
        this.arrowhead = arrowhead;
        this.ticks = ticks;
    }

    /**
     * An indicator for a section facing the given angle: a line of the given length through (x, y)
     * running across the direction the section faces, with an arrowhead at the end on the left as
     * you look that way, pointing the way the section faces.
     *
     * <p>On the plan the angle is a compass bearing, with 0 up the page. On the elevation there are
     * no bearings; see onElevation and lookingDown.
     */
    public static CrossSectionIndicator atAngle(
            float x, float y, float length, float angleDegrees) {
        return atAngle(x, y, length, angleDegrees, NO_MARKS);
    }

    /**
     * As atAngle, but with marks: distances in view units along the line from (x, y), to the right
     * as you look the way the section faces. The line runs from the station to the furthest mark
     * each way, with a tick at each. With no marks it is the given length, centred on (x, y). The
     * arrowhead and ticks are sized from the length either way.
     */
    public static CrossSectionIndicator atAngle(
            float x, float y, float length, float angleDegrees, float[] marks) {

        float from = -length / 2;
        float to = length / 2;
        if (marks.length > 0) {
            from = 0;
            to = 0;
            for (float mark : marks) {
                from = Math.min(from, mark);
                to = Math.max(to, mark);
            }
        }

        float angle = (float) Math.toRadians(angleDegrees);
        float alongX = (float) Math.cos(angle);
        float alongY = (float) Math.sin(angle);
        float startX = x + (from * alongX);
        float startY = y + (from * alongY);
        float endX = x + (to * alongX);
        float endY = y + (to * alongY);

        float arrowLength = length * ARROW_LENGTH_FRACTION;
        float innerX = startX + ((length * ARROW_INNER_OFFSET_FRACTION) * alongX);
        float innerY = startY + ((length * ARROW_INNER_OFFSET_FRACTION) * alongY);
        float arrowAngle = (float) Math.toRadians(Space2DUtils.adjustAngle(angleDegrees, -90));
        float tipX = startX + (arrowLength * (float) Math.cos(arrowAngle));
        float tipY = startY + (arrowLength * (float) Math.sin(arrowAngle));

        // Ticks run across the line, so along the way the section faces
        float tickX = length * TICK_HALF_LENGTH_FRACTION * -alongY;
        float tickY = length * TICK_HALF_LENGTH_FRACTION * alongX;
        float[] ticks = new float[marks.length * 4];
        for (int i = 0; i < marks.length; i++) {
            float markX = x + (marks[i] * alongX);
            float markY = y + (marks[i] * alongY);
            ticks[i * 4] = markX - tickX;
            ticks[i * 4 + 1] = markY - tickY;
            ticks[i * 4 + 2] = markX + tickX;
            ticks[i * 4 + 3] = markY + tickY;
        }

        return new CrossSectionIndicator(
                startX,
                startY,
                endX,
                endY,
                new float[] {innerX, innerY, startX, startY, tipX, tipY},
                ticks);
    }

    /**
     * An indicator for a vertical section on the elevation: an upright line through (x, y), the
     * section seen edge-on, with the arrowhead always at the top, pointing the way it faces.
     */
    public static CrossSectionIndicator onElevation(
            float x, float y, float length, boolean facingRight) {
        return onElevation(x, y, length, facingRight, NO_MARKS);
    }

    /** As onElevation, with marks as distances down the page from (x, y). */
    public static CrossSectionIndicator onElevation(
            float x, float y, float length, boolean facingRight, float[] marks) {
        // Facing right, the arrowhead is on the top end already, so facing left is its mirror image
        CrossSectionIndicator right = atAngle(x, y, length, FACING_RIGHT, marks);
        return facingRight ? right : right.mirroredAbout(x);
    }

    /**
     * An indicator for a horizontal section on the elevation: a level line through (x, y), with an
     * arrowhead pointing down, since the section is looked at from above.
     */
    public static CrossSectionIndicator lookingDown(float x, float y, float length) {
        return lookingDown(x, y, length, NO_MARKS);
    }

    /** As lookingDown, with marks as distances to the right on the page from (x, y). */
    public static CrossSectionIndicator lookingDown(float x, float y, float length, float[] marks) {
        // Facing down, the line's right as you look is to the left on the page
        float[] leftward = new float[marks.length];
        for (int i = 0; i < marks.length; i++) {
            leftward[i] = -marks[i];
        }
        return atAngle(x, y, length, FACING_DOWN, leftward);
    }

    private CrossSectionIndicator mirroredAbout(float x) {
        return new CrossSectionIndicator(
                2 * x - startX,
                startY,
                2 * x - endX,
                endY,
                mirroredXs(arrowhead, x),
                mirroredXs(ticks, x));
    }

    private static float[] mirroredXs(float[] points, float x) {
        float[] mirrored = points.clone();
        for (int i = 0; i < mirrored.length; i += 2) {
            mirrored[i] = 2 * x - mirrored[i];
        }
        return mirrored;
    }

    public float getStartX() {
        return startX;
    }

    public float getStartY() {
        return startY;
    }

    public float getEndX() {
        return endX;
    }

    public float getEndY() {
        return endY;
    }

    public float getArrowInnerX() {
        return arrowhead[0];
    }

    public float getArrowInnerY() {
        return arrowhead[1];
    }

    public float getArrowOuterX() {
        return arrowhead[2];
    }

    public float getArrowOuterY() {
        return arrowhead[3];
    }

    public float getArrowTipX() {
        return arrowhead[4];
    }

    public float getArrowTipY() {
        return arrowhead[5];
    }

    /** The ticks, as startX, startY, endX, endY for each, as Canvas.drawLines takes them. */
    public float[] getTicks() {
        return ticks;
    }
}
