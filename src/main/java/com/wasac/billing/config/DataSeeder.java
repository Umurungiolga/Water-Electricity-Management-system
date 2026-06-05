package com.wasac.billing.config;

import com.wasac.billing.domain.Tariff;
import com.wasac.billing.domain.User;
import com.wasac.billing.domain.enums.MeterType;
import com.wasac.billing.domain.enums.Role;
import com.wasac.billing.domain.enums.Status;
import com.wasac.billing.domain.enums.TariffType;
import com.wasac.billing.repository.TariffRepository;
import com.wasac.billing.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/**
 * Seeds a default admin (plus operator/finance demo accounts) and initial
 * tariff configuration so the system is usable immediately after startup.
 */
@Component
@Order(2)
@Slf4j
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final TariffRepository tariffRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin-email}")
    private String adminEmail;

    @Value("${app.seed.admin-password}")
    private String adminPassword;

    @Override
    public void run(ApplicationArguments args) {
        seedUser(adminEmail, adminPassword, "System Administrator", "0780000001", Role.ROLE_ADMIN);
        seedUser("operator@wasac.rw", "Operator@123", "Field Operator", "0780000002", Role.ROLE_OPERATOR);
        seedUser("finance@wasac.rw", "Finance@123", "Finance Officer", "0780000003", Role.ROLE_FINANCE);

        seedTariff(MeterType.WATER);
        seedTariff(MeterType.ELECTRICITY);
    }

    private void seedUser(String email, String rawPassword, String fullName, String phone, Role role) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        User user = User.builder()
                .fullName(fullName)
                .email(email.toLowerCase())
                .countryCode("+250")
                .phoneNumber(phone)
                .password(passwordEncoder.encode(rawPassword))
                .status(Status.ACTIVE)
                .roles(Set.of(role))
                .build();
        userRepository.save(user);
        log.info("Seeded {} account: {} / {}", role, email, rawPassword);
    }

    private void seedTariff(MeterType meterType) {
        if (!tariffRepository.findByMeterTypeOrderByVersionDesc(meterType).isEmpty()) {
            return;
        }
        // Seed initial active tariff effective well in the past so existing/current
        // billing cycles can resolve a tariff immediately.
        BigDecimal flatRate = meterType == MeterType.WATER
                ? new BigDecimal("323.00")    // FRW per m3 (illustrative)
                : new BigDecimal("212.00");    // FRW per kWh (illustrative)

        Tariff tariff = Tariff.builder()
                .meterType(meterType)
                .version(1)
                .tariffType(TariffType.FLAT)
                .flatRatePerUnit(flatRate)
                .serviceCharge(new BigDecimal("1000.00"))
                .vatPercentage(new BigDecimal("18.00"))
                .penaltyPercentage(new BigDecimal("5.00"))
                .effectiveFrom(LocalDate.of(2020, 1, 1))
                .active(true)
                .build();
        tariffRepository.save(tariff);
        log.info("Seeded initial {} tariff v1 (flat {} FRW/unit)", meterType, flatRate);
    }
}
