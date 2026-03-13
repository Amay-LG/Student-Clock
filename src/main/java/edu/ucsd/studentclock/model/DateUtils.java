package edu.ucsd.studentclock.model;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class DateUtils {
    public static Instant parseDate(String date) {
        // if time is missing
        if (date.endsWith("T")) {
            date = date + "00:00:00";
        }

        // if there is no time at all
        if (!date.contains("T")) {
            date = date + "T00:00:00";
        }

        // Instant requires Z
        if (!date.endsWith("Z")) {
            date = date + "Z";
        }

        return Instant.parse(date);
    }

    public static long daysBetween(String start, String end) {
        return ChronoUnit.DAYS.between(parseDate(start), parseDate(end));
    }
}
