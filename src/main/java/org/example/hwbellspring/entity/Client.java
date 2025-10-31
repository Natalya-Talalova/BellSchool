package org.example.hwbellspring.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "clients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Client {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String fullName;

  @Column(name = "passport_number", unique = true, length = 10, nullable = false)
  private String passportNumber;

  @Column(name = "phone_number", unique = true, length = 12, nullable = false)
  private String phoneNumber;
}