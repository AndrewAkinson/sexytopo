package org.hwyl.sexytopo.model.sketch;

import java.util.ArrayList;
import java.util.List;
import org.hwyl.sexytopo.model.geometry.Coord2D;
import org.hwyl.sexytopo.model.scan.SectionScan;

/**
 * How far a cross-section reaches from its station along one direction in its own frame (metres, x
 * right, y down). Worked out from the drawing and scan each time, so it never goes stale.
 */
public final class SectionReach {

    public final float from;
    public final float to;

    private SectionReach(float from, float to) {
        this.from = from;
        this.to = to;
    }

    /** The reach of the points along the unit direction (dx, dy), or null if there are none. */
    static SectionReach along(Iterable<Coord2D> points, float dx, float dy) {
        float from = Float.POSITIVE_INFINITY;
        float to = Float.NEGATIVE_INFINITY;
        for (Coord2D point : points) {
            float distance = point.x * dx + point.y * dy;
            from = Math.min(from, distance);
            to = Math.max(to, distance);
        }
        return from > to ? null : new SectionReach(from, to);
    }

    /** The reach of the drawn lines along (dx, dy), or null if nothing is drawn. */
    public static SectionReach ofDrawing(Sketch drawing, float dx, float dy) {
        List<Coord2D> points = new ArrayList<>();
        for (LineDetail line : drawing.getLineDetails()) {
            points.addAll(line.getPath());
        }
        return along(points, dx, dy);
    }

    /**
     * Where the reach marks go along (dx, dy): each end of the drawing, then each end of the scan
     * if there is one. Empty if there is neither.
     */
    public static float[] marks(Sketch drawing, SectionScan scan, float dx, float dy) {
        List<SectionReach> reaches = new ArrayList<>();
        reaches.add(ofDrawing(drawing, dx, dy));
        if (scan != null) {
            reaches.add(along(scan.getPointsInSection(), dx, dy));
        }
        List<Float> marks = new ArrayList<>();
        for (SectionReach reach : reaches) {
            if (reach != null) {
                marks.add(reach.from);
                marks.add(reach.to);
            }
        }
        float[] array = new float[marks.size()];
        for (int i = 0; i < array.length; i++) {
            array[i] = marks.get(i);
        }
        return array;
    }
}
