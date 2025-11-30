package com.hei.school.rentproject.entity;

import java.time.Duration;
import java.time.LocalDateTime;

public class CarRentalType extends RentalType {
    private final double pricePerHour = 10.0;

    public CarRentalType() {
        super("CAR", "Car rental");
    }

    @Override
    public double calculateRentalPrice(LocalDateTime start, LocalDateTime end) {
        long hours = Duration.between(start, end).toHours();
        if (hours <= 0) hours = 1; // minimum 1 hour
        return hours * pricePerHour;
    }
}
