package org.example.hwbellspring.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.example.hwbellspring.entity.Client;


/**
 * DTO for {@link Client}
 */
@Data
public class ClientCreateDto {

    @NotBlank
    @Size(min = 5, max = 255)
    private String fullName;

    @NotBlank @Pattern(regexp = "\\d{10}")
    private String passportNumber;

    @NotBlank @Pattern(regexp = "\\+7\\d{10}")
    private String phoneNumber;
}