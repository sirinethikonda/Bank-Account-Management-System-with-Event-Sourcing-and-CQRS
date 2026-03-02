package com.sirinethi.bankaccount.controller;

import com.sirinethi.bankaccount.command.CloseAccountCommand;
import com.sirinethi.bankaccount.command.CreateAccountCommand;
import com.sirinethi.bankaccount.command.DepositMoneyCommand;
import com.sirinethi.bankaccount.command.WithdrawMoneyCommand;
import com.sirinethi.bankaccount.model.events.types.BaseEvent;
import com.sirinethi.bankaccount.model.projections.AccountSummaryEntity;
import com.sirinethi.bankaccount.model.projections.TransactionHistoryEntity;
import com.sirinethi.bankaccount.service.command.AccountCommandService;
import com.sirinethi.bankaccount.service.query.AccountQueryService;
import com.sirinethi.bankaccount.service.query.PaginatedResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountCommandService commandService;
    private final AccountQueryService queryService;

    // --- Commands ---

    @PostMapping
    public ResponseEntity<Void> createAccount(@RequestBody CreateAccountCommand command) {
        commandService.handle(command);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/{accountId}/deposit")
    public ResponseEntity<Void> depositMoney(@PathVariable String accountId, @RequestBody DepositMoneyCommand command) {
        commandService.handle(accountId, command);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/{accountId}/withdraw")
    public ResponseEntity<Void> withdrawMoney(@PathVariable String accountId, @RequestBody WithdrawMoneyCommand command) {
        commandService.handle(accountId, command);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/{accountId}/close")
    public ResponseEntity<Void> closeAccount(@PathVariable String accountId, @RequestBody CloseAccountCommand command) {
        commandService.handle(accountId, command);
        return ResponseEntity.accepted().build();
    }

    // --- Queries ---

    @GetMapping("/{accountId}")
    public ResponseEntity<AccountSummaryEntity> getAccount(@PathVariable String accountId) {
        return ResponseEntity.ok(queryService.getAccountSummary(accountId));
    }

    @GetMapping("/{accountId}/events")
    public ResponseEntity<List<BaseEvent>> getAccountEvents(@PathVariable String accountId) {
        return ResponseEntity.ok(queryService.getAccountEvents(accountId));
    }

    @GetMapping("/{accountId}/balance-at/{timestamp}")
    public ResponseEntity<Map<String, Object>> getBalanceAt(
            @PathVariable String accountId,
            @PathVariable String timestamp) {
        ZonedDateTime zdt = ZonedDateTime.parse(timestamp);
        return ResponseEntity.ok(queryService.getBalanceAt(accountId, zdt));
    }

    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<PaginatedResponse<TransactionHistoryEntity>> getTransactions(
            @PathVariable String accountId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return ResponseEntity.ok(queryService.getTransactions(accountId, page, pageSize));
    }
}
