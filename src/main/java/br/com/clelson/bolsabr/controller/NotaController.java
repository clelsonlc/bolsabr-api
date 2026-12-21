package br.com.clelson.bolsabr.controller;

import br.com.clelson.bolsabr.dto.NotaRequest;
import br.com.clelson.bolsabr.dto.NotaResponse;
import br.com.clelson.bolsabr.service.NotaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/notas")
public class NotaController {

    private final NotaService notaService;

    public NotaController(NotaService notaService) {
        this.notaService = notaService;
    }

    @PostMapping
    public ResponseEntity<NotaResponse> lancarNota(@RequestBody @Valid NotaRequest request) {
        NotaResponse response = notaService.lancarNotaERatear(request);

        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{dataPregao}")
                .buildAndExpand(response.dataPregao())
                .toUri();

        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping
    public ResponseEntity<List<NotaResponse>> listarTodas() {
        List<NotaResponse> notas = notaService.listarTodas();
        return ResponseEntity.ok(notas);
    }

    @GetMapping("/{dataPregao}")
    public ResponseEntity<NotaResponse> consultar(@PathVariable LocalDate dataPregao) {
        NotaResponse response = notaService.buscarPorDataPregao(dataPregao);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{dataPregao}")
    public ResponseEntity<Void> excluir(@PathVariable LocalDate dataPregao) {
        notaService.excluirNota(dataPregao);
        return ResponseEntity.noContent().build();
    }
}
