// src/main/java/com/shopboch/model/enums/PaymentStatus.java
package com.shopboch.model.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum PaymentStatus {
    pending("En attente"),
    paid("Payé"),
    failed("Échoué");

    private final String label;

    PaymentStatus(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    public String getValue() {
        return this.name();
    }

    @JsonCreator
    public static PaymentStatus fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return pending;
        }

        // Chercher par nom (insensible à la casse)
        for (PaymentStatus status : PaymentStatus.values()) {
            if (status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }

        // Valeur par défaut
        return pending;
    }
}