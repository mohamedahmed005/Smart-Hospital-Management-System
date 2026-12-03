package com.careflow.pattern.observer;

public interface HospitalEventPublisher {
    void subscribe(HospitalEventListener listener);
    void unsubscribe(HospitalEventListener listener);
    void notifyListeners(HospitalEvent event);
}
