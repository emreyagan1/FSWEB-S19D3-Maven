package com.workintech.s19d2.controller;

import com.workintech.s19d2.entity.Account;
import com.workintech.s19d2.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/account", "/accounts"})
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping({"", "/"})
    public List<Account> findAll() {
        List<Account> result = accountService.findAll();
        return result == null ? List.of() : result;
    }

    @GetMapping("/{id}")
    public Account find(@PathVariable Long id) {
        Account account = accountService.find(id);
        if (account == null) throw new AccountNotFoundException(id);
        return account;
    }

    @PostMapping
    public Account save(@RequestBody Account account) {
        return accountService.save(account);
    }

    @PutMapping("/{id}")
    public Account update(@PathVariable Long id, @RequestBody Account request) {
        Account account = accountService.find(id);
        if (account == null) throw new AccountNotFoundException(id);
        account.setName(request.getName());
        return accountService.save(account);
    }

    @DeleteMapping("/{id}")
    public Account delete(@PathVariable Long id) {
        Account account = accountService.delete(id);
        if (account == null) throw new AccountNotFoundException(id);
        return account;
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    private static class AccountNotFoundException extends RuntimeException {
        private AccountNotFoundException(Long id) {
            super("Account not found: " + id);
        }
    }
}