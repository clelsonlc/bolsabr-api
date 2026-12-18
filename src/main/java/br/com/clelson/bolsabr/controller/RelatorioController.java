package br.com.clelson.bolsabr.controller;

import br.com.clelson.bolsabr.dto.ApuracaoVendaResponse;
import br.com.clelson.bolsabr.dto.OperacaoResponse;
import br.com.clelson.bolsabr.dto.PosicaoAtivoResponse;
import br.com.clelson.bolsabr.service.RelatorioService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/relatorios")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/extrato")
    public ResponseEntity<List<OperacaoResponse>> consultarExtrato(
            @RequestParam(name = "ticker") String ticker,
            @RequestParam(name = "inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(name = "fim") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok(relatorioService.consultarExtratoPorTickerEPeriodo(ticker, inicio, fim));
    }

    @GetMapping("/posicao")
    public ResponseEntity<List<PosicaoAtivoResponse>> consultarPosicaoCustodia() {
        return ResponseEntity.ok(relatorioService.calcularPosicaoCustodia());
    }

    @GetMapping("/vendas")
    public ResponseEntity<List<ApuracaoVendaResponse>> consultarApuracaoVendas() {
        return ResponseEntity.ok(relatorioService.apurarResultadoVendas());
    }
}
