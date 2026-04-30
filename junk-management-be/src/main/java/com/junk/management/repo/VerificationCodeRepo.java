package com.junk.management.repo;

import com.junk.management.model.VerificationCode;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VerificationCodeRepo extends JpaRepository<VerificationCode,Long> {
  Optional<VerificationCode> findByOtp(String otp);
}
