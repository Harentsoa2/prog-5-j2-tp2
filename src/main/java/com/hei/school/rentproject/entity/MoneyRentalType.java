package com.hei.school.rentproject.entity;

import java.time.Duration;
import java.time.LocalDateTime;

public class MoneyRentalType extends RentalType {

    private double pricePerHour = 1.2;

    public MoneyRentalType() {
        super("MONEY", "Money rental");
    }

    @Override
    public double calculateRentalPrice(LocalDateTime start, LocalDateTime end) {
        long hours = Duration.between(start, end).toHours();
        if (hours <= 0) hours = 1;
        return hours * pricePerHour;
    }
}
