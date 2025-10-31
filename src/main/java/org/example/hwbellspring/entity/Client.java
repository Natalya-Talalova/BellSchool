package org.example.hwbellspring.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Client {
  private Long id;
  private String fullName;
  private String passportNumber;
  private String phoneNumber;
}
