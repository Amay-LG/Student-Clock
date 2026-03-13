package edu.ucsd.studentclock.model;

import java.time.Clock;

public interface ITimeService {
    public void setClock(Clock clock);
    public String getTime();
}
