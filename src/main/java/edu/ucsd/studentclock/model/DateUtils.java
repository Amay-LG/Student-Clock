package edu.ucsd.studentclock.model;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Utility methods for parsing assignment date strings and comparing dates.
 */
public class DateUtils {
    /**
     * Parses a stored date string into an {@link Instant}. Date-only values are
     * treated as midnight UTC.
     *
     * @param date the date string to parse
     * @return the parsed instant
     */
    public static Instant parseDate(String date) {
        if (date.endsWith("T")) {
            date = date + "00:00:00";
        }

        if (!date.contains("T")) {
            date = date + "T00:00:00";
        }

        if (!date.endsWith("Z")) {
            date = date + "Z";
        }

        return Instant.parse(date);
    }

    /**
     * Returns the whole-day difference between two date strings.
     *
     * @param start the start date
     * @param end the end date
     * @return the number of days between the parsed dates
     */
    public static long daysBetween(String start, String end) {
        return ChronoUnit.DAYS.between(parseDate(start), parseDate(end));
    }
}
