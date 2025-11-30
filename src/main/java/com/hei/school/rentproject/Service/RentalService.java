package com.hei.school.rentproject.Service;


import com.hei.school.rentproject.entity.Rental;
import com.hei.school.rentproject.exception.ResourceNotFoundException;
import com.hei.school.rentproject.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RentalService {

    private final RentalRepository locationRepository;

    @Transactional
    public Rental save(Rental  rental ) {
        try {
            Rental  savedLocation = locationRepository.save(rental);
            log.info("Successfully saved location with id: {}", savedLocation.getId());
            return savedLocation;
        } catch (Exception ex) {
            log.error("Error saving location: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to save location", ex);
        }
    }

    public List<Rental > findAll() {
        try {
            List<Rental> locations = locationRepository.findAll();
            log.info("Retrieved {} locations", locations.size());
            return locations;
        } catch (Exception ex) {
            log.error("Error retrieving all locations: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to retrieve locations", ex);
        }
    }

    public Rental  findById(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Location with id {} not found", id);
                    return new ResourceNotFoundException("Location not found with id: " + id);
                });
    }

    @Transactional
    public void delete(Long id) {
        try {
            if (!locationRepository.existsById(id)) {
                log.warn("Attempted to delete non-existent location with id: {}", id);
                throw new ResourceNotFoundException("Location not found with id: " + id);
            }
            locationRepository.deleteById(id);
            log.info("Successfully deleted location with id: {}", id);
        } catch (ResourceNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Error deleting location with id {}: {}", id, ex.getMessage(), ex);
            throw new RuntimeException("Failed to delete location", ex);
        }
    }
}

