package com.estoque.controller;

import com.estoque.dto.MovimentacaoRequest;
import com.estoque.dto.MovimentacaoResponse;
import com.estoque.service.EstoqueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/movimentacoes")
public class MovimentacaoController {

    private final EstoqueService service;

    public MovimentacaoController(EstoqueService service) {
        this.service = service;
    }

    @GetMapping
    public List<MovimentacaoResponse> ultimas() {
        return service.ultimasMovimentacoes();
    }

    @PostMapping
    public ResponseEntity<MovimentacaoResponse> registrar(
            @Valid @RequestBody MovimentacaoRequest request,
            Authentication authentication) {
        MovimentacaoResponse resposta = service.movimentar(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }
}