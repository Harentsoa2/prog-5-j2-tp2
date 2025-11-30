package com.hei.school.rentproject.Service;


import com.hei.school.rentproject.entity.Renter;
import com.hei.school.rentproject.exception.ResourceNotFoundException;
import com.hei.school.rentproject.repository.RenterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RenterService {

    private final RenterRepository renterRepository;

    public Renter findById(Long id) {
        return renterRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Renter with id {} not found", id);
                    return new ResourceNotFoundException("Renter not found with id: " + id);
                });
    }
}

