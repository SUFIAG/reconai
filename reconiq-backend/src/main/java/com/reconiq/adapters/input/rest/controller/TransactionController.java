package com.reconiq.adapters.input.rest.controller;

import com.reconiq.application.dto.TransactionDTO;
import com.reconiq.application.mapper.TransactionMapper;
import com.reconiq.domain.enums.TransactionStatus;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.valueobject.TransactionId;
import com.reconiq.ports.input.GetTransactionsPort;
import com.reconiq.ports.output.TransactionRepositoryPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * PHASE 7: Transaction REST Controller
 * Handles transaction query operations
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Transaction query operations")
public class TransactionController {

    private final GetTransactionsPort getTransactionsPort;
    private final TransactionRepositoryPort transactionRepositoryPort;
    private final TransactionMapper transactionMapper;

    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by ID", description = "Retrieve a single transaction by ID")
    public ResponseEntity<TransactionDTO> getTransactionById(
            @PathVariable @NotBlank String id
    ) {
        log.debug("Get transaction by ID: {}", id);

        TransactionRecord transaction = getTransactionsPort.getById(TransactionId.of(id));
        TransactionDTO dto = transactionMapper.toDTO(transaction);

        return ResponseEntity.ok(dto);
    }

    @GetMapping
    @Operation(summary = "Get transactions", description = "Get paginated list of transactions with filtering")
    public ResponseEntity<Page<TransactionDTO>> getTransactions(
            @RequestParam(required = false) TransactionStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        log.debug("Get transactions - status: {}, startDate: {}, endDate: {}", status, startDate, endDate);

        Page<TransactionRecord> transactionsPage;

        if (status != null) {
            transactionsPage = transactionRepositoryPort.findByStatus(status, pageable);
        } else if (startDate != null && endDate != null) {
            transactionsPage = transactionRepositoryPort.findByDateRange(startDate, endDate, pageable);
        } else {
            // Return all transactions when no filter is applied
            transactionsPage = transactionRepositoryPort.findAll(pageable);
        }

        Page<TransactionDTO> dtoPage = transactionsPage.map(transactionMapper::toDTO);

        return ResponseEntity.ok(dtoPage);
    }

    @GetMapping("/unmatched")
    @Operation(summary = "Get unmatched transactions", description = "Get paginated list of unmatched transactions")
    public ResponseEntity<Page<TransactionDTO>> getUnmatchedTransactions(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        log.debug("Get unmatched transactions");

        Page<TransactionRecord> transactionsPage = transactionRepositoryPort.findUnmatched(pageable);
        Page<TransactionDTO> dtoPage = transactionsPage.map(transactionMapper::toDTO);

        return ResponseEntity.ok(dtoPage);
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get transaction statistics", description = "Get transaction counts by status")
    public ResponseEntity<TransactionStatistics> getStatistics() {
        log.debug("Get transaction statistics");

        long totalPending = transactionRepositoryPort.countByStatus(TransactionStatus.PENDING);
        long totalMatched = transactionRepositoryPort.countByStatus(TransactionStatus.MATCHED);
        long totalUnmatched = transactionRepositoryPort.countByStatus(TransactionStatus.UNMATCHED);
        long totalException = transactionRepositoryPort.countByStatus(TransactionStatus.EXCEPTION);

        TransactionStatistics stats = new TransactionStatistics(
                totalPending,
                totalMatched,
                totalUnmatched,
                totalException,
                totalPending + totalMatched + totalUnmatched + totalException
        );

        return ResponseEntity.ok(stats);
    }

    public record TransactionStatistics(
            long pending,
            long matched,
            long unmatched,
            long exception,
            long total
    ) {}
}