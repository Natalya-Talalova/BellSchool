package org.example.hwbellspring.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * DTO for {@link org.example.hwbellspring.entity.Client}
 */
@Data
@Setter
@Getter
public class ClientResponseDto {
    private Long id;
    private String fullName;
    private String passportNumber; // можно замаскировать: *******123
    private String phoneNumber;

    public void setPassportNumber(String s) {
    }
}