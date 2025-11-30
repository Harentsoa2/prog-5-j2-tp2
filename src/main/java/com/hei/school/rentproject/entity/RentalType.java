package com.hei.school.rentproject.entity;


import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public abstract class RentalType {

    private String code;
    private String description;

    public RentalType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public abstract double calculateRentalPrice(LocalDateTime start, LocalDateTime end);
}

