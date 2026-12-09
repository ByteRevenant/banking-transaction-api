package com.bank.api.service;

import com.bank.api.dto.AccountResponse;
import com.bank.api.entity.Account;
import com.bank.api.entity.User;
import com.bank.api.exception.ResourceNotFoundException;
import com.bank.api.repository.AccountRepository;
import com.bank.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Transactional
    public AccountResponse openAccount(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .owner(user)
                .balance(BigDecimal.ZERO)
                .build();

        accountRepository.save(account);
        return toResponse(account);
    }

    public List<AccountResponse> getMyAccounts(String username) {
        return accountRepository.findByOwnerUsername(username)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public AccountResponse getByAccountNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
        return toResponse(account);
    }

    private String generateAccountNumber() {
        // 10-digit numeric account number
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }

    private AccountResponse toResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .ownerUsername(account.getOwner().getUsername())
                .balance(account.getBalance())
                .build();
    }
}
