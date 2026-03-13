package edu.ucsd.studentclock.model;

import java.time.Clock;
import java.time.Instant;

public class TimeService implements ITimeService{
    private Clock clock;

    public TimeService() {
        this.clock = Clock.systemDefaultZone();
    }

    public TimeService(Clock clock) {
        this.clock = clock;
    }

    public void setClock(Clock clock) {
        this.clock = clock;
    }

    public String getTime() {
        return Instant.now(clock).toString();
    }
}
