package com.pluralsight.integration.market.model;

import java.util.Optional;

public enum OnlineOrderStatus {

    NEW,
    ACCEPTED,
    PREPARING,
    READY,
    COMPLETED;

    public Optional<OnlineOrderStatus> nextStatus() {
        return switch (this) {
            case NEW -> Optional.of(ACCEPTED);
            case ACCEPTED -> Optional.of(PREPARING);
            case PREPARING -> Optional.of(READY);
            case READY -> Optional.of(COMPLETED);
            case COMPLETED -> Optional.empty();
        };
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }

    public String displayName() {
        return switch (this) {
            case NEW -> "New";
            case ACCEPTED -> "Accepted";
            case PREPARING -> "Preparing";
            case READY -> "Ready";
            case COMPLETED -> "Completed";
        };
    }
}
