package com.frontreact.service;

import com.frontreact.domain.entity.Crop;
import com.frontreact.domain.entity.Greenhouse;
import com.frontreact.domain.repository.CropRepository;
import com.frontreact.domain.repository.GreenhouseRepository;
import com.frontreact.domain.repository.UserRepository;
import com.frontreact.exception.NotFoundException;
import com.frontreact.exception.ForbiddenException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(readOnly = true)
public class DomainValidator {

    private final UserRepository userRepository;
    private final GreenhouseRepository greenhouseRepository;
    private final CropRepository cropRepository;

    public DomainValidator(
        UserRepository userRepository,
        GreenhouseRepository greenhouseRepository,
        CropRepository cropRepository
    ) {
        this.userRepository = userRepository;
        this.greenhouseRepository = greenhouseRepository;
        this.cropRepository = cropRepository;
    }

    public void requireUserExists(String userId) {
        if (userId == null || !userRepository.existsById(userId)) {
            throw new NotFoundException("User not found");
        }
    }

    public Greenhouse requireGreenhouseOwned(String greenhouseId, String userId) {
        Greenhouse greenhouse = greenhouseRepository.findById(greenhouseId)
            .orElseThrow(() -> new NotFoundException("Greenhouse not found"));
        if (!greenhouse.getUserId().equals(userId)) {
            throw new ForbiddenException("Greenhouse does not belong to user");
        }
        return greenhouse;
    }

    public Crop requireCropOwned(String cropId, String userId) {
        Crop crop = cropRepository.findById(cropId)
            .orElseThrow(() -> new NotFoundException("Crop not found"));
        if (!crop.getUserId().equals(userId)) {
            throw new ForbiddenException("Crop does not belong to user");
        }
        return crop;
    }
}
