package org.hwyl.sexytopo.control.sketch;

import org.junit.Assert;
import org.junit.Test;

public class CrossSectionIndicatorTest {

    @Test
    public void testOnTheElevationTheArrowheadIsAtTheTopFacingEitherWay() {
        for (boolean facingRight : new boolean[] {true, false}) {
            CrossSectionIndicator indicator =
                    CrossSectionIndicator.onElevation(100, 50, 20, facingRight);

            float top = Math.min(indicator.getStartY(), indicator.getEndY());
            String message = facingRight ? "right" : "left";
            Assert.assertEquals(message, top, indicator.getArrowOuterY(), 1e-4f);
            Assert.assertEquals(
                    message, facingRight, indicator.getArrowTipX() > indicator.getArrowOuterX());
        }
    }

    @Test
    public void testLineRunsToTheReachMarksWithATickAtEach() {
        float[] lopsided = {-10, 30};
        // indicator at (100, 50) with marks -10 and 30, expected line ends and tick centres
        Object[][] cases = {
            {
                "plan facing north",
                CrossSectionIndicator.atAngle(100, 50, 20, 0, lopsided),
                new float[] {90, 50, 130, 50}
            },
            {
                "plan facing east",
                CrossSectionIndicator.atAngle(100, 50, 20, 90, lopsided),
                new float[] {100, 40, 100, 80}
            },
            {
                "plan, station outside the passage",
                CrossSectionIndicator.atAngle(100, 50, 20, 0, new float[] {5, 30}),
                new float[] {100, 50, 130, 50}
            },
            {
                "elevation facing left",
                CrossSectionIndicator.onElevation(100, 50, 20, false, lopsided),
                new float[] {100, 40, 100, 80}
            },
            {
                "elevation looking down",
                CrossSectionIndicator.lookingDown(100, 50, 20, lopsided),
                new float[] {130, 50, 90, 50}
            },
        };
        for (Object[] c : cases) {
            String what = (String) c[0];
            CrossSectionIndicator indicator = (CrossSectionIndicator) c[1];
            float[] ends = (float[]) c[2];
            Assert.assertEquals(what, ends[0], indicator.getStartX(), 1e-4f);
            Assert.assertEquals(what, ends[1], indicator.getStartY(), 1e-4f);
            Assert.assertEquals(what, ends[2], indicator.getEndX(), 1e-4f);
            Assert.assertEquals(what, ends[3], indicator.getEndY(), 1e-4f);
        }
    }

    @Test
    public void testTicksCrossTheLineAtEachMark() {
        float[] ticks =
                CrossSectionIndicator.atAngle(100, 50, 20, 0, new float[] {-10, 30}).getTicks();
        // two upright ticks, 4 long, centred on the marks
        Assert.assertArrayEquals(new float[] {90, 48, 90, 52, 130, 48, 130, 52}, ticks, 1e-4f);
    }

    @Test
    public void testNoMarksKeepsTheCentredLine() {
        CrossSectionIndicator indicator = CrossSectionIndicator.atAngle(100, 50, 20, 0);
        Assert.assertEquals(90, indicator.getStartX(), 1e-4f);
        Assert.assertEquals(110, indicator.getEndX(), 1e-4f);
        Assert.assertEquals(0, indicator.getTicks().length);
    }
}
