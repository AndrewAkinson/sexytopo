package org.hwyl.sexytopo.model.scan;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.hwyl.sexytopo.model.survey.Station;

/**
 * A survey's scans, one for each station that has one. Held against the Station rather than its
 * name, so a scan follows its station through a rename. Lines that match no station, or can't be
 * read, are kept as they are so nothing in the file is lost, unless their scan is on a station.
 */
public class SurveyScans {

    private final Map<Station, SectionScan> stationsToScans = new LinkedHashMap<>();
    private final List<UnmatchedLine> unmatchedLines = new ArrayList<>();

    /** A line kept as it was, with its scan name or null if that can't be read. */
    private static class UnmatchedLine {
        final String line;
        final String scanName;

        UnmatchedLine(String line, String scanName) {
            this.line = line;
            this.scanName = scanName;
        }
    }

    public SectionScan get(Station station) {
        return stationsToScans.get(station);
    }

    /**
     * Sets the station's scan, returning the one it replaces or null. A scan is on one station, so
     * any unmatched line for it is dropped.
     */
    public SectionScan put(Station station, SectionScan scan) {
        String scanName = scan.getScanName();
        unmatchedLines.removeIf(unmatched -> scanName.equals(unmatched.scanName));
        return stationsToScans.put(station, scan);
    }

    /** The station a scan is held against, or null if none. */
    public Station findStation(String scanName) {
        for (Map.Entry<Station, SectionScan> entry : stationsToScans.entrySet()) {
            if (entry.getValue().getScanName().equals(scanName)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public SectionScan remove(Station station) {
        return stationsToScans.remove(station);
    }

    public Map<Station, SectionScan> getStationsToScans() {
        return Collections.unmodifiableMap(stationsToScans);
    }

    /** Keeps a line as it is, unless its scan is already on a station. scanName may be null. */
    public void addUnmatchedLine(String line, String scanName) {
        if (scanName == null || findStation(scanName) == null) {
            unmatchedLines.add(new UnmatchedLine(line, scanName));
        }
    }

    public List<String> getUnmatchedLines() {
        List<String> lines = new ArrayList<>(unmatchedLines.size());
        for (UnmatchedLine unmatched : unmatchedLines) {
            lines.add(unmatched.line);
        }
        return Collections.unmodifiableList(lines);
    }

    public boolean isEmpty() {
        return stationsToScans.isEmpty() && unmatchedLines.isEmpty();
    }
}
