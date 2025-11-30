package com.hei.school.rentproject.entity;

import java.time.Duration;
import java.time.LocalDateTime;

public class PCRentalType extends RentalType {

    private double pricePerHour = 5.0;

    public PCRentalType() {
        super("PC", "PC rental");
    }

    @Override
    public double calculateRentalPrice(LocalDateTime start, LocalDateTime end) {
        long hours = Duration.between(start, end).toHours();
        if (hours <= 0) hours = 1;
        return hours * pricePerHour;
    }
}
