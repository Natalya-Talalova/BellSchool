package org.example.hwbellspring.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.example.hwbellspring.entity.Client;

import java.io.Serializable;

/**
 * DTO for {@link Client}
 */
@Data
@Getter
@Setter
public class ClientCreateDto {

    @NotBlank
    @Size(min = 5, max = 255)
    private String fullName;

    @NotBlank @Pattern(regexp = "\\d{10}")
    private String passportNumber;

    @NotBlank @Pattern(regexp = "\\+7\\d{10}")
    private String phoneNumber;
}