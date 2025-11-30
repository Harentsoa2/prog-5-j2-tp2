package com.hei.school.rentproject.entity;


import java.time.Duration;
import java.time.LocalDateTime;

public class HouseRentalType extends RentalType {

    private final double pricePerDay = 200.0;

    public HouseRentalType() {
        super("HOUSE", "House rental");
    }

    @Override
    public double calculateRentalPrice(LocalDateTime start, LocalDateTime end) {
        long days = Duration.between(start, end).toDays();
        if (days <= 0) days = 1; // minimum 1 day
        return days * pricePerDay;
    }
}
