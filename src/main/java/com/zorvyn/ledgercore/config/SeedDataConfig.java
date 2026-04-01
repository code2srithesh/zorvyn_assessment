package com.zorvyn.ledgercore.config;

import com.zorvyn.ledgercore.entity.FinancialRecord;
import com.zorvyn.ledgercore.entity.RecordType;
import com.zorvyn.ledgercore.entity.Role;
import com.zorvyn.ledgercore.entity.User;
import com.zorvyn.ledgercore.entity.UserStatus;
import com.zorvyn.ledgercore.repository.FinancialRecordRepository;
import com.zorvyn.ledgercore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SeedDataConfig implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FinancialRecordRepository recordRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            seedUsers();
        }
        if (recordRepository.count() == 0) {
            seedRecords();
        }
    }

    private void seedUsers() {
        User admin = User.builder()
                .fullName("Admin User")
                .email("admin@zorvyn.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();

        User analyst = User.builder()
                .fullName("Data Analyst")
                .email("analyst@zorvyn.com")
                .password(passwordEncoder.encode("analyst123"))
                .role(Role.ANALYST)
                .status(UserStatus.ACTIVE)
                .build();

        User viewer = User.builder()
                .fullName("ReadOnly Viewer")
                .email("viewer@zorvyn.com")
                .password(passwordEncoder.encode("viewer123"))
                .role(Role.VIEWER)
                .status(UserStatus.ACTIVE)
                .build();

        userRepository.saveAll(Arrays.asList(admin, analyst, viewer));
    }

    private void seedRecords() {
        User admin = userRepository.findByEmail("admin@zorvyn.com").orElseThrow();

        List<FinancialRecord> records = Arrays.asList(
                createRecord(admin, "5000.00", RecordType.INCOME, "Salary", LocalDate.now().minusMonths(2),
                        "Base salary"),
                createRecord(admin, "1200.00", RecordType.INCOME, "Freelance",
                        LocalDate.now().minusMonths(2).plusDays(5), "Upwork consulting"),
                createRecord(admin, "1500.00", RecordType.EXPENSE, "Rent", LocalDate.now().minusMonths(2).plusDays(1),
                        "Apartment rent"),
                createRecord(admin, "200.00", RecordType.EXPENSE, "Food", LocalDate.now().minusMonths(2).plusDays(10),
                        "Groceries & Dining"),

                createRecord(admin, "5000.00", RecordType.INCOME, "Salary", LocalDate.now().minusMonths(1),
                        "Base salary"),
                createRecord(admin, "800.00", RecordType.EXPENSE, "Travel", LocalDate.now().minusMonths(1).plusDays(15),
                        "Flight tickets"),
                createRecord(admin, "150.00", RecordType.EXPENSE, "Entertainment",
                        LocalDate.now().minusMonths(1).plusDays(20), "Concert"),
                createRecord(admin, "1500.00", RecordType.EXPENSE, "Rent", LocalDate.now().minusMonths(1).plusDays(1),
                        "Apartment rent"),

                createRecord(admin, "5000.00", RecordType.INCOME, "Salary", LocalDate.now(), "Base salary"),
                createRecord(admin, "300.00", RecordType.INCOME, "Investment", LocalDate.now().minusDays(5),
                        "Dividend payout"),
                createRecord(admin, "1500.00", RecordType.EXPENSE, "Rent", LocalDate.now().plusDays(1),
                        "Apartment rent"),
                createRecord(admin, "400.00", RecordType.EXPENSE, "Food", LocalDate.now().minusDays(2), "Groceries"));

        recordRepository.saveAll(records);
    }

    private FinancialRecord createRecord(User user, String amount, RecordType type, String category, LocalDate date,
            String notes) {
        return FinancialRecord.builder()
                .amount(new BigDecimal(amount))
                .type(type)
                .category(category)
                .recordDate(date)
                .notes(notes)
                .createdBy(user)
                .deleted(false)
                .build();
    }
}