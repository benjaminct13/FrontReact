package com.frontreact.service;

import com.frontreact.exception.ConflictException;
import com.frontreact.exception.NotFoundException;
import com.frontreact.api.request.CreateCropRequest;
import com.frontreact.api.response.CropResponse;
import com.frontreact.api.request.UpdateCropRequest;
import com.frontreact.domain.entity.Crop;
import com.frontreact.domain.repository.CropRepository;
 
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;


@Service
@Transactional
public class CropService {

    private final CropRepository cropRepository;
    private final IdProvider idProvider;
    private final DomainValidator domainValidator;
    
    public CropService(CropRepository cropRepository, IdProvider idProvider, DomainValidator domainValidator) {
        this.cropRepository = cropRepository;
        this.idProvider = idProvider;
        this.domainValidator = domainValidator;
    }

    @Transactional(readOnly = true)
    public List<CropResponse> findAll(String userId) {
        List<Crop> items = userId == null ? cropRepository.findAll() : cropRepository.findByUserId(userId);
        return items.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CropResponse findById(String id) {
        Crop crop = cropRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Crop not found"));
        return toResponse(crop);
    }

    public CropResponse create(CreateCropRequest request) {
        domainValidator.requireUserExists(request.userId());
        validateRanges(request.minTemperature(), request.maxTemperature(), request.minHumidity(), request.maxHumidity(), request.minSoilMoisture(), request.maxSoilMoisture());

        String normalizedName = normalize(request.name());
        if (cropRepository.existsByUserIdAndNameNormalized(request.userId(), normalizedName)) {
            throw new ConflictException("Crop name already exists for this user");
        }

        Crop crop = new Crop();
        long seq = idProvider.nextSequence(IdConstants.SEQ_CROP);
        crop.setId(IdConstants.format(IdConstants.PREF_CRO, seq));
        assignValues(crop, request.userId(), request.name(), normalizedName, request.minTemperature(), request.maxTemperature(), request.minHumidity(), request.maxHumidity(), request.minSoilMoisture(), request.maxSoilMoisture());
        return toResponse(cropRepository.save(crop));
    }

    public CropResponse update(String id, UpdateCropRequest request) {
        Crop crop = cropRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Crop not found"));

        domainValidator.requireUserExists(request.userId());
        validateRanges(request.minTemperature(), request.maxTemperature(), request.minHumidity(), request.maxHumidity(), request.minSoilMoisture(), request.maxSoilMoisture());

        String normalizedName = normalize(request.name());
        if (cropRepository.existsByUserIdAndNameNormalizedAndIdNot(request.userId(), normalizedName, id)) {
            throw new ConflictException("Crop name already exists for this user");
        }

        assignValues(crop, request.userId(), request.name(), normalizedName, request.minTemperature(), request.maxTemperature(), request.minHumidity(), request.maxHumidity(), request.minSoilMoisture(), request.maxSoilMoisture());
        return toResponse(cropRepository.save(crop));
    }

    public void delete(String id) {
        if (!cropRepository.existsById(id)) {
            throw new NotFoundException("Crop not found");
        }
        cropRepository.deleteById(id);
    }

    

    private void validateRanges(
        BigDecimal minTemperature,
        BigDecimal maxTemperature,
        BigDecimal minHumidity,
        BigDecimal maxHumidity,
        BigDecimal minSoilMoisture,
        BigDecimal maxSoilMoisture
    ) {
        if (minTemperature.compareTo(maxTemperature) >= 0) {
            throw new IllegalArgumentException("minTemperature must be lower than maxTemperature");
        }
        if (minHumidity.compareTo(maxHumidity) >= 0) {
            throw new IllegalArgumentException("minHumidity must be lower than maxHumidity");
        }
        if (minSoilMoisture.compareTo(maxSoilMoisture) >= 0) {
            throw new IllegalArgumentException("minSoilMoisture must be lower than maxSoilMoisture");
        }
    }

    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private void assignValues(
        Crop crop,
        String userId,
        String name,
        String normalizedName,
        BigDecimal minTemperature,
        BigDecimal maxTemperature,
        BigDecimal minHumidity,
        BigDecimal maxHumidity,
        BigDecimal minSoilMoisture,
        BigDecimal maxSoilMoisture
    ) {
        crop.setUserId(userId);
        crop.setName(name.trim());
        crop.setNameNormalized(normalizedName);
        crop.setMinTemperature(minTemperature);
        crop.setMaxTemperature(maxTemperature);
        crop.setMinHumidity(minHumidity);
        crop.setMaxHumidity(maxHumidity);
        crop.setMinSoilMoisture(minSoilMoisture);
        crop.setMaxSoilMoisture(maxSoilMoisture);
    }

    private CropResponse toResponse(Crop crop) {
        return new CropResponse(
            crop.getId(),
            crop.getUserId(),
            crop.getName(),
            crop.getMinTemperature(),
            crop.getMaxTemperature(),
            crop.getMinHumidity(),
            crop.getMaxHumidity(),
            crop.getMinSoilMoisture(),
            crop.getMaxSoilMoisture(),
            crop.getCreatedAt(),
            crop.getUpdatedAt()
        );
    }
}
