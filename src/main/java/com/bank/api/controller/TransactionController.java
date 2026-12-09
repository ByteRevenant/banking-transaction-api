package com.bank.api.controller;

import com.bank.api.dto.AmountRequest;
import com.bank.api.dto.TransactionResponse;
import com.bank.api.dto.TransferRequest;
import com.bank.api.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/{accountNumber}/deposit")
    public ResponseEntity<TransactionResponse> deposit(@PathVariable String accountNumber,
                                                         @Valid @RequestBody AmountRequest request) {
        return ResponseEntity.ok(transactionService.deposit(accountNumber, request.getAmount()));
    }

    @PostMapping("/{accountNumber}/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(@PathVariable String accountNumber,
                                                          @Valid @RequestBody AmountRequest request) {
        return ResponseEntity.ok(transactionService.withdraw(accountNumber, request.getAmount()));
    }

    @PostMapping("/{accountNumber}/transfer")
    public ResponseEntity<TransactionResponse> transfer(@PathVariable String accountNumber,
                                                          @Valid @RequestBody TransferRequest request) {
        return ResponseEntity.ok(transactionService.transfer(accountNumber, request.getToAccountNumber(), request.getAmount()));
    }

    @GetMapping("/{accountNumber}/history")
    public ResponseEntity<List<TransactionResponse>> history(@PathVariable String accountNumber) {
        return ResponseEntity.ok(transactionService.getHistory(accountNumber));
    }
}
