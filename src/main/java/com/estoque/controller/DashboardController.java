package com.estoque.controller;

import com.estoque.dto.DashboardResponse;
import com.estoque.service.EstoqueService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final EstoqueService service;

    public DashboardController(EstoqueService service) {
        this.service = service;
    }

    @GetMapping
    public DashboardResponse resumo() {
        return service.dashboard();
    }
}