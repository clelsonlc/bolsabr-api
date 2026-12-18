package br.com.clelson.bolsabr.controller;

import br.com.clelson.bolsabr.dto.OperacaoRequest;
import br.com.clelson.bolsabr.dto.OperacaoResponse;
import br.com.clelson.bolsabr.service.OperacaoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/operacoes")
public class OperacaoController {

    private final OperacaoService operacaoService;

    public OperacaoController(OperacaoService operacaoService) {
        this.operacaoService = operacaoService;
    }

    @PostMapping
    public ResponseEntity<OperacaoResponse> incluir(@RequestBody @Valid OperacaoRequest request) {
        OperacaoResponse response = operacaoService.incluir(request);

        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping
    public ResponseEntity<List<OperacaoResponse>> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return ResponseEntity.ok(operacaoService.listar(data));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OperacaoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(operacaoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OperacaoResponse> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid OperacaoRequest request) {
        return ResponseEntity.ok(operacaoService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        operacaoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
