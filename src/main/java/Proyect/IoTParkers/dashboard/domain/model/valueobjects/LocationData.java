package Proyect.IoTParkers.dashboard.domain.model.valueobjects;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Location Data Value Object
 * Represents geographical location with coordinates and address
 */
@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LocationData {
    private Double latitude;
    private Double longitude;
    private String address;
}
