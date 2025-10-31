package org.example.hwbellspring.dto;

import lombok.Data;

/**
 * DTO for {@link org.example.hwbellspring.entity.Client}
 */
@Data
public class ClientResponseDto {
    private Long id;
    private String fullName;
    private String passportNumber; // можно замаскировать: *******123
    private String phoneNumber;

    public void setPassportNumber(String passportNumber) {
        if (passportNumber != null && passportNumber.length() > 3) {
            this.passportNumber = "*******" + passportNumber.substring(passportNumber.length() - 3);
        } else {
            this.passportNumber = passportNumber;
        }
    }

}