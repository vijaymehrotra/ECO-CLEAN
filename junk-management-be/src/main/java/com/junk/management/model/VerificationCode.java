package com.junk.management.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerificationCode {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String otp;
  private String email;
  private Date expirationDate;

  public VerificationCode(String otp, String email, Date expirationDate) {
    this.otp = otp;
    this.email = email;
    this.expirationDate = expirationDate;
  }
}
