package com.hei.school.rentproject.controller;


import com.hei.school.rentproject.entity.Rental;
import com.hei.school.rentproject.manager.RentalManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalManager manager;

    @PostMapping("/create")
    public ResponseEntity<List<Rental>> createRentals(@RequestBody List<Rental> rentals) {
        log.info("Received request to create {} rentals", rentals.size());
        List<Rental> createdRentals = manager.createRentals(rentals);
        log.info("Successfully created rentals, returning {} total rentals", createdRentals.size());
        return new ResponseEntity<>(createdRentals, HttpStatus.CREATED);
    }

    @PutMapping("/update")
    public ResponseEntity<List<Rental>> updateRental(@RequestBody Rental rental) {
        log.info("Received request to update rental with id: {}", rental.getId());
        List<Rental> updatedRentals = manager.updateRental(rental);
        log.info("Successfully updated rental, returning {} total rentals", updatedRentals.size());
        return new ResponseEntity<>(updatedRentals, HttpStatus.OK);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Rental>> getAllRentals() {
        log.info("Received request to get all rentals");
        List<Rental> rentals = manager.listRentals();
        log.info("Returning {} rentals", rentals.size());
        return new ResponseEntity<>(rentals, HttpStatus.OK);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<List<Rental>> deleteRental(@PathVariable Long id) {
        log.info("Received request to delete rental with id: {}", id);
        manager.deleteRental(id);
        List<Rental> remainingRentals = manager.listRentals();
        log.info("Successfully deleted rental, returning {} remaining rentals", remainingRentals.size());
        return new ResponseEntity<>(remainingRentals, HttpStatus.OK);
    }
}
