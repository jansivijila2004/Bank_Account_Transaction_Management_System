package com.springboot.bank.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.springboot.bank.model.BankAccount;
import com.springboot.bank.service.BankAccountService;

@RestController
@RequestMapping("/accounts")
public class BankAccountController {

    @Autowired
    private BankAccountService service;

    @GetMapping
    public ResponseEntity<?> getAllAccounts() {
        List<BankAccount> accounts = service.getAllAccounts();
        if (accounts.isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "No accounts found");
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(accounts);
    }

    @PostMapping
    public ResponseEntity<?> createAccount(@RequestBody BankAccount account) {
        Map<String, String> error = new HashMap<>();

        if (account.getBalance() == null) {
            error.put("error", "Balance is required");
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

        if (account.getBalance() < 0) {
            error.put("error", "Balance cannot be negative");
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

        if (account.getBalance() < 1000) {
            error.put("error", "Initial balance must be at least ₹1000");
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

        BankAccount saved = service.createAccount(account);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/deposit/{amount}")
    public ResponseEntity<?> deposit(@PathVariable Long id,@PathVariable Double amount) {

        if (amount <= 0) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Deposit amount must be greater than zero");
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

        BankAccount account = service.deposit(id, amount);
        if (account == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Account not found");
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Deposit successful");
        response.put("accountId", account.getId());
        response.put("balance", account.getBalance());
        response.put("lastTransactionType", "DEPOSIT");
        response.put("lastTransactionAmount", amount);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/withdraw/{amount}")
    public ResponseEntity<?> withdraw(
            @PathVariable Long id,
            @PathVariable Double amount) {

        if (amount <= 0) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Withdraw amount must be greater than zero");
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

        BankAccount account = service.withdraw(id, amount);
        if (account == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Account not found");
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }

        if ("NEGATIVE_BALANCE".equals(account.getStatus())) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Insufficient balance");
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Withdrawal successful");
        response.put("accountId", account.getId());
        response.put("balance", account.getBalance());
        response.put("lastTransactionType", "WITHDRAW");
        response.put("lastTransactionAmount", amount);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<?> checkBalance(@PathVariable Long id) {
        Double balance = service.getBalance(id);
        if (balance == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Account not found");
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(balance);
    }
}