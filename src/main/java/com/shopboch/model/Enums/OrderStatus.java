// src/main/java/com/shopboch/model/enums/OrderStatus.java
package com.shopboch.model.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum OrderStatus {
    pending("En attente"),
    processing("En traitement"),
    shipped("Expédiée"),
    delivered("Livrée"),
    cancelled("Annulée");

    private final String label;

    OrderStatus(String label) {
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
    public static OrderStatus fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return pending;
        }

        // Chercher par nom (insensible à la casse)
        for (OrderStatus status : OrderStatus.values()) {
            if (status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }

        // Valeur par défaut
        return pending;
    }
}