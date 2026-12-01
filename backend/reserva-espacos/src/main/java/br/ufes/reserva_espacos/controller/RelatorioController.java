package br.ufes.reserva_espacos.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.ufes.reserva_espacos.dto.relatoriodto.IndicadoresDTO;
import br.ufes.reserva_espacos.entity.RelatorioUtilizacao;
import br.ufes.reserva_espacos.service.RelatorioService;

@RestController
@RequestMapping("/relatorios")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/indicadores")
    public IndicadoresDTO obterIndicadores(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return relatorioService.obterIndicadores(inicio, fim);
    }

    @PostMapping("/gerar")
    public ResponseEntity<RelatorioUtilizacao> gerarRelatorio(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.status(HttpStatus.CREATED).body(relatorioService.gerarESalvarRelatorio(inicio, fim));
    }

    @GetMapping
    public List<RelatorioUtilizacao> listar() {
        return relatorioService.listarRelatorios();
    }
}
