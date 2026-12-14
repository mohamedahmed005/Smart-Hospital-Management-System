package com.careflow.pattern.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class DefaultEventPublisher implements HospitalEventPublisher {
    private final List<HospitalEventListener> listeners = new CopyOnWriteArrayList<>();

    @Override
    public void subscribe(HospitalEventListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    @Override
    public void unsubscribe(HospitalEventListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    @Override
    public void notifyListeners(HospitalEvent event) {
        if (event == null) {
            return;
        }
        for (HospitalEventListener listener : listeners) {
            listener.onHospitalEvent(event);
        }
    }
}