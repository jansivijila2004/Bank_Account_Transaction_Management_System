package com.springboot.bank.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.springboot.bank.model.BankAccount;
import com.springboot.bank.repository.BankAccountRepository;

@Service
public class BankAccountService {

    @Autowired
    private BankAccountRepository repo;
    
    public List<BankAccount> getAllAccounts() {
        return repo.findAll();
    }

    public BankAccount createAccount(BankAccount account) {
        account.setStatus("SUCCESS");
        account.setLastTransactionType("ACCOUNT_CREATED");
        account.setLastTransactionAmount(account.getBalance());
        account.setLastTransactionAt(LocalDateTime.now());

        return repo.save(account);
    }

    public BankAccount deposit(Long id, Double amount) {
        BankAccount acc = repo.findById(id).orElse(null);
        if (acc == null) {
            return null;
        }

        acc.setBalance(acc.getBalance() + amount);
        acc.setLastTransactionType("DEPOSIT");
        acc.setLastTransactionAmount(amount);
        acc.setLastTransactionAt(LocalDateTime.now());
        acc.setStatus("SUCCESS");

        return repo.save(acc);
    }

    public BankAccount withdraw(Long id, Double amount) {
        BankAccount acc = repo.findById(id).orElse(null);
        if (acc == null) {
            return null;
        }

        if (acc.getBalance() - amount < 0) {
            acc.setStatus("NEGATIVE_BALANCE");
            return acc; // do NOT save
        }

        acc.setBalance(acc.getBalance() - amount);
        acc.setLastTransactionType("WITHDRAW");
        acc.setLastTransactionAmount(amount);
        acc.setLastTransactionAt(LocalDateTime.now());
        acc.setStatus("SUCCESS");

        return repo.save(acc);
    }

    public Double getBalance(Long id) {
        BankAccount acc = repo.findById(id).orElse(null);
        if (acc == null) {
            return null;
        }
        return acc.getBalance();
    }
}