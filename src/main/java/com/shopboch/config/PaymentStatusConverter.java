// src/main/java/com/shopboch/config/PaymentStatusConverter.java
package com.shopboch.config;

import com.shopboch.model.enums.PaymentStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PaymentStatusConverter implements AttributeConverter<PaymentStatus, String> {

    @Override
    public String convertToDatabaseColumn(PaymentStatus attribute) {
        return attribute == null ? "pending" : attribute.name();
    }

    @Override
    public PaymentStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) return PaymentStatus.pending;
        // Utilise votre méthode fromString existante
        return PaymentStatus.fromString(dbData);
    }
}