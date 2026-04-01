package com.zorvyn.ledgercore.service;

import com.zorvyn.ledgercore.dto.request.RecordRequest;
import com.zorvyn.ledgercore.dto.response.RecordResponse;
import com.zorvyn.ledgercore.entity.FinancialRecord;
import com.zorvyn.ledgercore.entity.RecordType;
import com.zorvyn.ledgercore.entity.User;
import com.zorvyn.ledgercore.exception.ResourceNotFoundException;
import com.zorvyn.ledgercore.exception.UnauthorizedActionException;
import com.zorvyn.ledgercore.repository.FinancialRecordRepository;
import com.zorvyn.ledgercore.repository.RecordSpecification;
import com.zorvyn.ledgercore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class RecordService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    @Transactional
    public RecordResponse createRecord(RecordRequest request) {
        User currentUser = getCurrentUser();

        FinancialRecord record = FinancialRecord.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory())
                .recordDate(request.getRecordDate())
                .notes(request.getNotes())
                .createdBy(currentUser)
                .deleted(false)
                .build();

        return mapToResponse(recordRepository.save(record));
    }

    public Page<RecordResponse> getAllRecords(
            RecordType type, String category, LocalDate startDate, LocalDate endDate,
            BigDecimal minAmount, BigDecimal maxAmount, String keyword, Pageable pageable) {

        Specification<FinancialRecord> spec = Specification.where(RecordSpecification.isNotDeleted())
                .and(RecordSpecification.hasType(type))
                .and(RecordSpecification.hasCategory(category))
                .and(RecordSpecification.dateBetween(startDate, endDate))
                .and(RecordSpecification.amountBetween(minAmount, maxAmount))
                .and(RecordSpecification.notesContain(keyword));

        return recordRepository.findAll(spec, pageable).map(this::mapToResponse);
    }

    public RecordResponse getRecordById(Long id) {
        return mapToResponse(findById(id));
    }

    @Transactional
    public RecordResponse updateRecord(Long id, RecordRequest request) {
        FinancialRecord record = findById(id);

        // Security check, usually admin or the creator can edit (for simplicity, only
        // ADMIN can in our role setup, which is enforced at controller level)
        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory());
        record.setRecordDate(request.getRecordDate());
        record.setNotes(request.getNotes());

        return mapToResponse(recordRepository.save(record));
    }

    @Transactional
    public void deleteRecord(Long id) {
        FinancialRecord record = findById(id);
        record.setDeleted(true);
        recordRepository.save(record);
    }

    private FinancialRecord findById(Long id) {
        return recordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial record not found with id: " + id));
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedActionException("Current active user context invalid"));
    }

    private RecordResponse mapToResponse(FinancialRecord record) {
        return RecordResponse.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .type(record.getType())
                .category(record.getCategory())
                .recordDate(record.getRecordDate())
                .notes(record.getNotes())
                .createdById(record.getCreatedBy().getId())
                .createdByName(record.getCreatedBy().getFullName())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .build();
    }
}