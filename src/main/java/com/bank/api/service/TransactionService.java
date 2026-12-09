package com.bank.api.service;

import com.bank.api.dto.TransactionResponse;
import com.bank.api.entity.Account;
import com.bank.api.entity.Transaction;
import com.bank.api.entity.TransactionType;
import com.bank.api.exception.InsufficientBalanceException;
import com.bank.api.exception.ResourceNotFoundException;
import com.bank.api.repository.AccountRepository;
import com.bank.api.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public TransactionResponse deposit(String accountNumber, BigDecimal amount) {
        Account account = getAccountOrThrow(accountNumber);

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        Transaction txn = Transaction.builder()
                .type(TransactionType.DEPOSIT)
                .amount(amount)
                .toAccount(account)
                .timestamp(LocalDateTime.now())
                .build();

        transactionRepository.save(txn);
        return toResponse(txn);
    }

    @Transactional
    public TransactionResponse withdraw(String accountNumber, BigDecimal amount) {
        Account account = getAccountOrThrow(accountNumber);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance in account " + accountNumber);
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        Transaction txn = Transaction.builder()
                .type(TransactionType.WITHDRAWAL)
                .amount(amount)
                .fromAccount(account)
                .timestamp(LocalDateTime.now())
                .build();

        transactionRepository.save(txn);
        return toResponse(txn);
    }

    @Transactional
    public TransactionResponse transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        Account fromAccount = getAccountOrThrow(fromAccountNumber);
        Account toAccount = getAccountOrThrow(toAccountNumber);

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance in account " + fromAccountNumber);
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Transaction txn = Transaction.builder()
                .type(TransactionType.TRANSFER)
                .amount(amount)
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .timestamp(LocalDateTime.now())
                .build();

        transactionRepository.save(txn);
        return toResponse(txn);
    }

    public List<TransactionResponse> getHistory(String accountNumber) {
        Account account = getAccountOrThrow(accountNumber);
        return transactionRepository
                .findByFromAccountIdOrToAccountIdOrderByTimestampDesc(account.getId(), account.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Account getAccountOrThrow(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
    }

    private TransactionResponse toResponse(Transaction txn) {
        return TransactionResponse.builder()
                .id(txn.getId())
                .type(txn.getType().name())
                .amount(txn.getAmount())
                .fromAccountNumber(txn.getFromAccount() != null ? txn.getFromAccount().getAccountNumber() : null)
                .toAccountNumber(txn.getToAccount() != null ? txn.getToAccount().getAccountNumber() : null)
                .timestamp(txn.getTimestamp())
                .status(txn.getStatus())
                .build();
    }
}
