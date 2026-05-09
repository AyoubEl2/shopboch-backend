// src/main/java/com/shopboch/config/OrderStatusConverter.java
package com.shopboch.config;

import com.shopboch.model.enums.OrderStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class OrderStatusConverter implements AttributeConverter<OrderStatus, String> {

    @Override
    public String convertToDatabaseColumn(OrderStatus attribute) {
        return attribute == null ? "pending" : attribute.name();
    }

    @Override
    public OrderStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) return OrderStatus.pending;
        // Utilise votre méthode fromString existante
        return OrderStatus.fromString(dbData);
    }
}