package com.sirinethi.bankaccount.controller;

import com.sirinethi.bankaccount.service.query.AccountQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/projections")
@RequiredArgsConstructor
public class ProjectionController {

    private final AccountQueryService queryService;

    @PostMapping("/rebuild")
    public ResponseEntity<Map<String, String>> rebuildProjections() {
        queryService.rebuildProjections();
        return ResponseEntity.accepted().body(Map.of("message", "Projection rebuild initiated."));
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getProjectionStatus() {
        return ResponseEntity.ok(queryService.getProjectionStatus());
    }
}
