package com.careflow.exception;

public class InvalidStateTransitionException extends HospitalException {
    private final String currentStatus;
    private final String attemptedAction;

    public InvalidStateTransitionException(String currentStatus, String attemptedAction) {
        super("INVALID_STATE_TRANSITION", "Cannot perform " + attemptedAction + " while in state " + currentStatus);
        this.currentStatus = currentStatus;
        this.attemptedAction = attemptedAction;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public String getAttemptedAction() {
        return attemptedAction;
    }
}
