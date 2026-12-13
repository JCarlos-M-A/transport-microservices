package com.mobility.transport.driver;

import com.mobility.transport.common.InvalidRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DriverServiceTest {
    @Mock
    private DriverRepository driverRepository;
    @InjectMocks
    private DriverService driverService;

    @Test
    void rejectsDuplicateLicenseNumber() {
        CreateDriverRequestDTO request = new CreateDriverRequestDTO("Ana", "LIC-123");
        when(driverRepository.existsByLicenseNumber("LIC-123")).thenReturn(true);

        assertThatThrownBy(() -> driverService.create(request))
                .isInstanceOf(InvalidRequestException.class);
        verify(driverRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }
}

