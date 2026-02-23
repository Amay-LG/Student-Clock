package edu.ucsd.studentclock.presenter.ObserverSubjectInterfaces;

public interface Subject {
    void addObserver(Observer o);
    void removeObserver(Observer o);
    void notifyObservers();
}
