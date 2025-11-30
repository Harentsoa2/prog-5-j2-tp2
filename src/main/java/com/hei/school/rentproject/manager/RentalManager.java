package com.hei.school.rentproject.manager;


// All occurrences of Location -> Rental (class, variable names, methods, logs, etc.)
// LocationService -> RentalService
// LocationStatus -> RentalStatus
// Renter unchanged

import com.hei.school.rentproject.Service.RentalService;
import com.hei.school.rentproject.Service.RenterService;
import com.hei.school.rentproject.entity.Rental;
import com.hei.school.rentproject.entity.RentalStatus;
import com.hei.school.rentproject.entity.Renter;
import com.hei.school.rentproject.exception.InvalidOperationException;
import com.hei.school.rentproject.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RentalManager {

    private final RentalService rentalService;
    private final RenterService renterService;

    @Transactional
    public List<Rental> createRentals(List<Rental> rentals) {
        log.info("Starting creation of {} rentals", rentals.size());

        if (rentals == null || rentals.isEmpty()) {
            log.warn("Attempted to create empty or null rental list");
            throw new InvalidOperationException("Rental list cannot be empty");
        }

        List<Rental> createdRentals = new ArrayList<>();

        for (int i = 0; i < rentals.size(); i++) {
            Rental rental = rentals.get(i);

            try {
                validateRentalForCreation(rental, i);

                if (rental.getRenter() != null && rental.getRenter().getId() != null) {
                    Renter renter = renterService.findById(rental.getRenter().getId());
                    rental.setRenter(renter);
                    log.debug("Associated renter id {} with rental at index {}", renter.getId(), i);
                }

                Rental savedRental = rentalService.save(rental);
                createdRentals.add(savedRental);
                log.info("Created rental {} of {} (id: {})", i + 1, rentals.size(), savedRental.getId());

            } catch (ResourceNotFoundException ex) {
                log.error("Failed to create rental at index {}: {}", i, ex.getMessage());
                throw ex;
            } catch (Exception ex) {
                log.error("Unexpected error creating rental at index {}: {}", i, ex.getMessage(), ex);
                throw new InvalidOperationException("Failed to create rental at index " + i + ": " + ex.getMessage());
            }
        }

        log.info("Successfully created {} rentals", createdRentals.size());
        return rentalService.findAll();
    }

    @Transactional
    public List<Rental> updateRental(Rental rental) {
        log.info("Starting update of rental with id: {}", rental.getId());

        if (rental.getId() == null) {
            log.warn("Attempted to update rental without providing id");
            throw new InvalidOperationException("Rental id is required for update");
        }

        Rental existing = rentalService.findById(rental.getId());
        log.debug("Found existing rental with id: {}", existing.getId());

        try {
            boolean updated = false;

            if (rental.getStatus() != null) {
                validateStatusTransition(existing.getStatus(), rental.getStatus());
                existing.setStatus(rental.getStatus());
                updated = true;
                log.debug("Updated status to: {}", rental.getStatus());
            }

            if (rental.getRentalType() != null) {
                existing.setRentalType(rental.getRentalType());
                updated = true;
                log.debug("Updated type to: {}", rental.getRentalType());
            }

            if (rental.getPrice() > 0) {
                if (rental.getPrice() < 0) {
                    throw new InvalidOperationException("Price cannot be negative");
                }
                existing.setPrice(rental.getPrice());
                updated = true;
                log.debug("Updated price to: {}", rental.getPrice());
            }

            if (rental.getStartDateTime() != null) {
                validateDateTime(rental.getStartDateTime(), existing.getEndDateTime());
                existing.setStartDateTime(rental.getStartDateTime());
                updated = true;
                log.debug("Updated start date/time to: {}", rental.getStartDateTime());
            }

            if (rental.getEndDateTime() != null) {
                validateDateTime(existing.getStartDateTime(), rental.getEndDateTime());
                existing.setEndDateTime(rental.getEndDateTime());
                updated = true;
                log.debug("Updated end date/time to: {}", rental.getEndDateTime());
            }

            if (rental.getRenter() != null && rental.getRenter().getId() != null) {
                Renter renter = renterService.findById(rental.getRenter().getId());
                existing.setRenter(renter);
                updated = true;
                log.debug("Updated renter to id: {}", renter.getId());
            }

            if (!updated) {
                log.warn("No fields were updated for rental id: {}", rental.getId());
                throw new InvalidOperationException("No valid fields provided for update");
            }

            rentalService.save(existing);
            log.info("Successfully updated rental with id: {}", existing.getId());

        } catch (ResourceNotFoundException | InvalidOperationException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error updating rental id {}: {}", rental.getId(), ex.getMessage(), ex);
            throw new InvalidOperationException("Failed to update rental: " + ex.getMessage());
        }

        return rentalService.findAll();
    }


    @Transactional
    public void deleteRental(Long id) {
        log.info("Starting deletion of rental with id: {}", id);

        if (id == null || id <= 0) {
            log.warn("Attempted to delete rental with invalid id: {}", id);
            throw new InvalidOperationException("Invalid rental id");
        }

        try {
            rentalService.delete(id);
            log.info("Successfully deleted rental with id: {}", id);
        } catch (ResourceNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error deleting rental id {}: {}", id, ex.getMessage(), ex);
            throw new InvalidOperationException("Failed to delete rental: " + ex.getMessage());
        }
    }

    public List<Rental> listRentals() {
        log.info("Retrieving all rentals");
        return rentalService.findAll();
    }

    private void validateRentalForCreation(Rental rental, int index) {
        if (rental == null) {
            throw new InvalidOperationException("Rental at index " + index + " is null");
        }

        if (rental.getRentalType() == null) {
            throw new InvalidOperationException("Rental type is required at index " + index);
        }

        if (rental.getPrice() < 0) {
            throw new InvalidOperationException("Price cannot be negative at index " + index);
        }

        if (rental.getStartDateTime() == null) {
            throw new InvalidOperationException("Start date/time is required at index " + index);
        }

        if (rental.getEndDateTime() == null) {
            throw new InvalidOperationException("End date/time is required at index " + index);
        }

        if (rental.getStartDateTime().isAfter(rental.getEndDateTime())) {
            throw new InvalidOperationException("Start date/time cannot be after end date/time at index " + index);
        }

        if (rental.getStatus() == null) {
            throw new InvalidOperationException("Status is required at index " + index);
        }
    }

    private void validateDateTime(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        if (startDateTime != null && endDateTime != null && startDateTime.isAfter(endDateTime)) {
            throw new InvalidOperationException("Start date/time cannot be after end date/time");
        }
    }

    private void validateStatusTransition(RentalStatus currentStatus,
                                          RentalStatus newStatus) {

        if (currentStatus == RentalStatus.FINISHED &&
                newStatus != RentalStatus.FINISHED) {
            throw new InvalidOperationException(
                    "Cannot change status from FINISHED to " + newStatus
            );
        }

        if (currentStatus == RentalStatus.CANCELLED &&
                newStatus != RentalStatus.CANCELLED) {
            throw new InvalidOperationException(
                    "Cannot change status from CANCELLED to " + newStatus
            );
        }

        log.debug("Status transition from {} to {} is valid", currentStatus, newStatus);
    }
}

