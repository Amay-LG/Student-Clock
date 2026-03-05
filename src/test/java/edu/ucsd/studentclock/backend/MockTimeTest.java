package edu.ucsd.studentclock.backend;

import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.repository.Repository;
import edu.ucsd.studentclock.datasource.SQLDataSource;
import edu.ucsd.studentclock.util.TimeFormatter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

public class MockTimeTest {

    private Model model;

    @BeforeEach
    void setup() {
        Repository repo = new Repository(new SQLDataSource());
        model = new Model(repo);
        model.clearData();
    }

    // BDD Scenario 1: Setting mock time

    @Test
    @DisplayName("Setting mock time stores the value in model")
    void testSetMockTimeStoresValue() {
        String mockTime = "2026-02-16T16:00:00Z"; 
        model.setMockTime(mockTime);
        assertEquals(mockTime, model.getTime());
    }

    @Test
    @DisplayName("isUsingMockTime returns true after setMockTime")
    void testIsUsingMockTimeReturnsTrueAfterSet() {
        model.setMockTime("2026-02-16T16:00:00Z");
        assertTrue(model.isUsingMockTime());
    }

    @Test
    @DisplayName("Mock time formats to correct PST display string")
    void testMockTimeFormatsCorrectly() {
        // 2026-02-16T16:00:00Z => February 16, 2026 08:00 PST
        model.setMockTime("2026-02-16T16:00:00Z");
        String formatted = TimeFormatter.formatTimeFullToPst(model.getTime());
        assertEquals("February 16, 2026 08:00", formatted);
    }

    // BDD Scenario 2: Clearing mock time

    @Test
    @DisplayName("setCurrTime clears mock time")
    void testSetCurrTimeClearsMockTime() {
        model.setMockTime("2026-02-16T16:00:00Z");
        model.setCurrTime();
        assertFalse(model.isUsingMockTime());
    }

    @Test
    @DisplayName("getTime returns live time after setCurrTime")
    void testGetTimeReturnsLiveTimeAfterClear() {
        model.setMockTime("2026-02-16T16:00:00Z");
        model.setCurrTime();
        String liveTime = model.getTime();
        assertNotEquals("2026-02-16T16:00:00Z", liveTime);
        assertDoesNotThrow(() -> Instant.parse(liveTime));
    }

    // additional edge cases not covered in original BDD scenarios

    @Test
    @DisplayName("Setting mock time twice overwrites the first value")
    void testSetMockTimeTwiceOverwrites() {
        model.setMockTime("2026-02-16T16:00:00Z");
        model.setMockTime("2026-03-01T20:00:00Z"); 
        assertEquals("2026-03-01T20:00:00Z", model.getTime());
        String formatted = TimeFormatter.formatTimeFullToPst(model.getTime());
        assertEquals("March 1, 2026 12:00", formatted);
    }

    @Test
    @DisplayName("setCurrTime when no mock was ever set does not throw")
    void testSetCurrTimeWithNoMockDoesNotThrow() {
        assertDoesNotThrow(() -> model.setCurrTime());
        assertFalse(model.isUsingMockTime());
    }

    @Test
    @DisplayName("isUsingMockTime is false before any mock time is set")
    void testIsUsingMockTimeInitiallyFalse() {
        assertFalse(model.isUsingMockTime());
    }

    @Test
    @DisplayName("Midnight UTC crosses date boundary: displays correct PST date")
    void testMidnightUTCDisplaysCorrectPSTDate() {
        // 2026-02-17T00:00:00Z => February 16, 2026 16:00 PST (NOT Feb 17)
        model.setMockTime("2026-02-17T00:00:00Z");
        String formatted = TimeFormatter.formatTimeFullToPst(model.getTime());
        assertEquals("February 16, 2026 16:00", formatted);
    }

    @Test
    @DisplayName("Single-digit day formats without a leading zero")
    void testSingleDigitDayNoLeadingZero() {
        // formatter uses "d" not "dd", so February 6 not February 06
        model.setMockTime("2026-02-06T16:00:00Z"); // Feb 6, 08:00 PST
        String formatted = TimeFormatter.formatTimeFullToPst(model.getTime());
        assertEquals("February 6, 2026 08:00", formatted);
    }

    @Test
    @DisplayName("DST spring forward: time after 2 AM on March 8 uses UTC-7 (PDT)")
    void testDSTSpringForward() {
        // DST starts 2026-03-08 at 2:00 AM PST → clocks jump to 3:00 AM PDT
        // 2026-03-08T10:00:00Z = 3:00 AM PDT (UTC-7), not 2:00 AM PST (UTC-8)
        model.setMockTime("2026-03-08T10:00:00Z");
        String formatted = TimeFormatter.formatTimeFullToPst(model.getTime());
        assertEquals("March 8, 2026 03:00", formatted);
    }

    @Test
    @DisplayName("Malformed input to TimeFormatter returns the raw string")
    void testMalformedInputReturnsRawString() {
        String bad = "not-a-date";
        String result = TimeFormatter.formatTimeFullToPst(bad);
        assertEquals(bad, result);
    }
}
