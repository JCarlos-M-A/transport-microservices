package com.mobility.transport.driver;

public final class DriverMapper {
    private DriverMapper() {
    }

    public static DriverResponseDTO toResponse(Driver driver) {
        return new DriverResponseDTO( driver.getId()
                                    , driver.getName()
                                    , driver.getLicenseNumber()
                                    , driver.isActive() );
    }
}

