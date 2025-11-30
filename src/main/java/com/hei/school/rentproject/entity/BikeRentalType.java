package com.hei.school.rentproject.entity;

import java.time.Duration;
import java.time.LocalDateTime;

public class BikeRentalType extends RentalType {

    private final double pricePerHour = 3.0;

    public BikeRentalType() {
        super("BIKE", "Bike rental");
    }

    @Override
    public double calculateRentalPrice(LocalDateTime start, LocalDateTime end) {
        long hours = Duration.between(start, end).toHours();
        if (hours <= 0) hours = 1;
        return hours * pricePerHour;
    }
}
