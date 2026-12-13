package com.mobility.transport.driver;

import com.mobility.transport.common.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DriverService {
    private final DriverRepository driverRepository;

    @Transactional
    public DriverResponseDTO create(CreateDriverRequestDTO request) {
        String licenseNumber = request.licenseNumber().trim();
        if (driverRepository.existsByLicenseNumber(licenseNumber)) {
            throw new InvalidRequestException("El número de licencia ya existe");
        }
        Driver driver = new Driver();
        driver.setName(request.name().trim());
        driver.setLicenseNumber(licenseNumber);
        driver.setActive(true);
        return DriverMapper.toResponse(driverRepository.save(driver));
    }

    @Transactional(readOnly = true)
    public List<DriverResponseDTO> listActive() {
        return driverRepository.findByActiveTrue().stream().map(DriverMapper::toResponse).toList();
    }
}

