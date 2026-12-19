package com.careflow.pattern.observer;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultEventPublisher implements HospitalEventPublisher {
    private final Set<HospitalEventListener> listeners = ConcurrentHashMap.newKeySet();

    @Override
    public void subscribe(HospitalEventListener listener) {
        if (listener != null) {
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
            try {
                listener.onHospitalEvent(event);
            } catch (RuntimeException ex) {
                System.err.println("Listener failed to handle event " + event + ": " + ex.getMessage());
            }
        }
    }
}