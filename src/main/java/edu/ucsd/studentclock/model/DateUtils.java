package edu.ucsd.studentclock.model;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class DateUtils {
    public static Instant parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        if (!dateStr.endsWith("Z")) dateStr += "Z";
        return Instant.parse(dateStr);
    }

    public static long daysBetween(String start, String end) {
        return ChronoUnit.DAYS.between(parseDate(start), parseDate(end));
    }
}
