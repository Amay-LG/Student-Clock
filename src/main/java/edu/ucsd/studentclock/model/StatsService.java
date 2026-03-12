package edu.ucsd.studentclock.model;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import edu.ucsd.studentclock.repository.Repository;

public class StatsService implements IStatsService{
    private final Repository repo;
    private final ZoneId pstZone = ZoneId.of("America/Los_Angeles");
    private final ITimeService timeService;

    public StatsService(Repository repo, ITimeService timeService) {
        this.repo = repo;
        this.timeService = timeService;
    }

    public int studyHrsRemaining() {
        // Get the weekly commitment in minutes
        int weeklyHours = repo.getWeeklyHours();
        int weeklyMinutes = weeklyHours * 60;

        // Get all time entries
        List<TimeEntry> allEntries = repo.getTotalTimeEntries();

        if (allEntries == null || allEntries.isEmpty()) {
            return weeklyMinutes;
        }

        // Calculate start of current week (Monday at 00:00 PST)
        // Use mock time if set, otherwise use current time
        Instant currentTime = DateUtils.parseDate(timeService.getTime());
        LocalDateTime now = LocalDateTime.ofInstant(currentTime, pstZone);

        // Calculate Monday of the current week
        // If today is Sunday, go back to previous Monday (6 days ago)
        // Otherwise, go back to the most recent Monday
        int dayOfWeek = now.getDayOfWeek().getValue(); // Monday=1, Sunday=7
        int daysToSubtract = (dayOfWeek == 7) ? 6 : (dayOfWeek - 1);
        LocalDateTime startOfWeek = now.minusDays(daysToSubtract).with(LocalTime.MIN);
        Instant weekStart = startOfWeek.atZone(pstZone).toInstant();

        // Sum minutes logged this week
        int minutesLoggedThisWeek = 0;
        for (TimeEntry entry : allEntries) {
            // Skip entries with null start times (defensive programming)
            if (entry.getStartTime() == null) {
                continue;
            }

            Instant entryTime = DateUtils.parseDate(entry.getStartTime());
            if (entryTime.isAfter(weekStart) || entryTime.equals(weekStart)) {
                minutesLoggedThisWeek += (int) entry.getDurationMins();
            }
        }

        // Calculate remaining minutes
        int remaining = weeklyMinutes - minutesLoggedThisWeek;

        // Don't allow negative - show 0 if over commitment
        remaining = Math.max(0, remaining);
        return (int) Math.ceil(remaining);
    }
}
