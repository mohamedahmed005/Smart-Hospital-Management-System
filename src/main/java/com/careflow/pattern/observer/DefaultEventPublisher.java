package com.careflow.pattern.observer;

import java.util.ArrayList;
import java.util.List;

public class DefaultEventPublisher implements HospitalEventPublisher {
    private final List<HospitalEventListener> listeners;

    public DefaultEventPublisher() {
        this.listeners = new ArrayList<>();
    }

    @Override
    public void subscribe(HospitalEventListener listener) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void unsubscribe(HospitalEventListener listener) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void notifyListeners(HospitalEvent event) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
