package org.hwyl.sexytopo.model.sketch;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.hwyl.sexytopo.model.geometry.Coord2D;
import org.hwyl.sexytopo.model.scan.SectionScan;
import org.junit.Assert;
import org.junit.Test;

public class SectionReachTest {

    private static final float DELTA = 0.0001f;

    // a lopsided drawing: 1 m left, 3 m right, 0.5 m up, 2 m down
    private static Sketch drawing() {
        Sketch sketch = new Sketch();
        List<LineDetail> lines = new ArrayList<>();
        lines.add(
                new LineDetail(
                        new ArrayList<>(Arrays.asList(new Coord2D(-1, 0), new Coord2D(0, -0.5f))),
                        Colour.BLACK));
        lines.add(
                new LineDetail(
                        new ArrayList<>(Arrays.asList(new Coord2D(3, 1), new Coord2D(0, 2))),
                        Colour.BLACK));
        sketch.setLineDetails(lines);
        return sketch;
    }

    // a scan with returns 2 m left and 4 m up, as SectionScan puts them in the section
    private static SectionScan scan() {
        List<SectionScan.Point> points =
                Arrays.asList(
                        new SectionScan.Point(90, 2000, 50), new SectionScan.Point(0, 4000, 50));
        return new SectionScan("b1", SectionScan.Facing.ON, null, points, null, "");
    }

    @Test
    public void testMarks() {
        float diagonal = (float) Math.sqrt(0.5);
        // drawing, scan, direction x and y, expected marks
        Object[][] cases = {
            {drawing(), null, 1f, 0f, new float[] {-1, 3}},
            {drawing(), null, 0f, 1f, new float[] {-0.5f, 2}},
            {new Sketch(), scan(), 1f, 0f, new float[] {-2, 0}},
            {drawing(), scan(), 0f, 1f, new float[] {-0.5f, 2, -4, 0}},
            {drawing(), null, diagonal, diagonal, new float[] {-diagonal, 4 * diagonal}},
            {new Sketch(), null, 1f, 0f, new float[] {}},
        };
        for (Object[] c : cases) {
            float[] marks =
                    SectionReach.marks(
                            (Sketch) c[0], (SectionScan) c[1], (float) c[2], (float) c[3]);
            float[] expected = (float[]) c[4];
            String what = Arrays.toString(expected);
            Assert.assertEquals(what, expected.length, marks.length);
            for (int i = 0; i < expected.length; i++) {
                Assert.assertEquals(what, expected[i], marks[i], DELTA);
            }
        }
    }
}
