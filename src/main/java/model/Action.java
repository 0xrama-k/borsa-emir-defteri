package model;

import java.time.LocalDateTime;

public class Action {
    private final String actionType;
    private final int orderId;
    private final String description;
    private final LocalDateTime timestamp;

    public Action(String actionType, int orderId, String description) {
        this.actionType = actionType;
        this.orderId = orderId;
        this.description = description;
        this.timestamp = LocalDateTime.now();
    }

    public String getActionType() {
        return actionType;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return timestamp + " | " + actionType + " | Order ID: " + orderId + " | " + description;
    }
}
