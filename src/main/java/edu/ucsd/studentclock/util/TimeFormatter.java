package edu.ucsd.studentclock.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;


public class TimeFormatter {

    // Longer format
    // MM dd, yyyy HH:mm
    public static String formatTimeFullToPst(String isoInstant) {
        try {
            System.out.println("Good Output");
            Instant instant = Instant.parse(isoInstant);
            LocalDateTime dt = LocalDateTime.ofInstant(instant, ZoneId.of("America/Los_Angeles"));
            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy HH:mm");
            return dt.format(fmt);
        } catch (Exception e) {
            System.out.println("Malformed Date Output");
            return isoInstant;
        }
    }

    // Shorter format, for use in BD Presenter
    // MM/dd
    public static String formatTimeShortToPST(LocalDateTime date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd");
        return formatter.format(date);
    }

    public static String formatTimeFullToUTC(String isoInstant) {
        try {
            System.out.println("Good Output");
            Instant instant = Instant.parse(isoInstant);
            LocalDateTime dt = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy HH:mm");
            return dt.format(fmt);
        } catch (Exception e) {
            System.out.println("Malformed Date Output");
            return isoInstant;
        }
    }
}

