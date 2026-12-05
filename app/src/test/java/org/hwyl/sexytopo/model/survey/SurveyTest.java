package org.hwyl.sexytopo.model.survey;

import java.util.Arrays;
import org.hwyl.sexytopo.control.survey.SurveyUpdater;
import org.hwyl.sexytopo.model.geometry.Coord2D;
import org.hwyl.sexytopo.model.geometry.Projection2D;
import org.hwyl.sexytopo.model.sketch.Colour;
import org.hwyl.sexytopo.model.sketch.CrossSection;
import org.hwyl.sexytopo.model.sketch.CrossSection.Orientation;
import org.hwyl.sexytopo.model.sketch.CrossSectionDetail;
import org.hwyl.sexytopo.model.sketch.Sketch;
import org.hwyl.sexytopo.testutils.BasicTestSurveyCreator;
import org.junit.Assert;
import org.junit.Test;

public class SurveyTest {

    @Test
    public void testAddedLegCanBeUndone() {
        Survey baseSurvey = BasicTestSurveyCreator.createStraightNorth();
        baseSurvey.undoAddLeg();
        Assert.assertEquals(2, baseSurvey.getAllLegs().size());
    }

    @Test
    public void testAddedSplayCanBeUndone() {
        Survey baseSurvey = BasicTestSurveyCreator.createStraightNorth();
        SurveyUpdater.update(baseSurvey, new Leg(5, 0, 0));
        baseSurvey.undoAddLeg();
        Assert.assertEquals(3, baseSurvey.getAllLegs().size());
    }

    @Test
    public void testSurveyCanBeConnected() {
        Survey baseSurvey = BasicTestSurveyCreator.createStraightNorth();
        Survey otherSurvey = BasicTestSurveyCreator.createRightRight();
        baseSurvey.connect(
                baseSurvey.getActiveStation(), otherSurvey, otherSurvey.getActiveStation());
        Assert.assertTrue(baseSurvey.isConnectedTo(otherSurvey));
        Assert.assertEquals(1, baseSurvey.getConnectedSurveys().size());
    }

    @Test
    public void testSurveyCanBeDisconnected() throws Exception {
        Survey baseSurvey = BasicTestSurveyCreator.createStraightNorth();
        Survey otherSurvey = BasicTestSurveyCreator.createRightRight();
        baseSurvey.connect(
                baseSurvey.getActiveStation(), otherSurvey, otherSurvey.getActiveStation());
        baseSurvey.disconnect(baseSurvey.getActiveStation(), otherSurvey);
        Assert.assertFalse(baseSurvey.isConnectedTo(otherSurvey));
        Assert.assertEquals(0, baseSurvey.getConnectedSurveys().size());
    }

    @Test
    public void testSketchChangeMeansAutosaveRequired() {
        Survey survey = new Survey();
        survey.setAutosaved(true);
        survey.getPlanSketch().addTextDetail(new Coord2D(1, 2), "note", Colour.BLACK, 1);
        Assert.assertFalse(survey.isAutosaved());
    }

    @Test
    public void testAutosavingCoversSketches() {
        Survey survey = new Survey();
        survey.getElevationSketch().addTextDetail(new Coord2D(1, 2), "note", Colour.BLACK, 1);
        survey.setAutosaved(true);
        Assert.assertTrue(survey.isAutosaved());
    }

    @Test
    public void testCrossSectionToMark() {
        Orientation vertical = Orientation.VERTICAL;
        Orientation horizontal = Orientation.HORIZONTAL;
        // shown projection, plan section, elevation section, which is marked
        Object[][] cases = {
            {Projection2D.PLAN, vertical, null, "plan"},
            {Projection2D.EXTENDED_ELEVATION, vertical, null, "plan"},
            {Projection2D.PLAN, null, vertical, "elevation"},
            {Projection2D.EXTENDED_ELEVATION, null, vertical, "elevation"},
            {Projection2D.EXTENDED_ELEVATION, horizontal, null, null},
            {Projection2D.PLAN, null, horizontal, null},
            {Projection2D.PLAN, vertical, vertical, "plan"},
            {Projection2D.EXTENDED_ELEVATION, vertical, vertical, "elevation"},
            {Projection2D.PLAN, null, null, null},
        };
        for (Object[] c : cases) {
            Survey survey = new Survey();
            Station station = survey.getOrigin();
            CrossSectionDetail plan =
                    addSection(survey.getPlanSketch(), station, (Orientation) c[1]);
            CrossSectionDetail elevation =
                    addSection(survey.getElevationSketch(), station, (Orientation) c[2]);
            CrossSectionDetail expected =
                    "plan".equals(c[3]) ? plan : "elevation".equals(c[3]) ? elevation : null;
            Assert.assertSame(
                    Arrays.toString(c),
                    expected,
                    survey.getCrossSectionToMark((Projection2D) c[0], station));
        }
    }

    @Test
    public void testCrossSectionDetailPrefersPlan() {
        Survey survey = new Survey();
        Station station = survey.getOrigin();
        Assert.assertNull(survey.getCrossSectionDetail(station));
        CrossSectionDetail elevation =
                addSection(survey.getElevationSketch(), station, Orientation.HORIZONTAL);
        Assert.assertSame(elevation, survey.getCrossSectionDetail(station));
        CrossSectionDetail plan = addSection(survey.getPlanSketch(), station, Orientation.VERTICAL);
        Assert.assertSame(plan, survey.getCrossSectionDetail(station));
    }

    /** Adds a section of this orientation at the station, or nothing if it is null. */
    private static CrossSectionDetail addSection(
            Sketch sketch, Station station, Orientation orientation) {
        if (orientation == null) {
            return null;
        }
        CrossSection section =
                orientation == Orientation.VERTICAL
                        ? new CrossSection(station, 0)
                        : CrossSection.horizontal(station);
        CrossSectionDetail detail = new CrossSectionDetail(section, Coord2D.ORIGIN);
        sketch.addCrossSection(detail);
        return detail;
    }
}
