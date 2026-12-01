package br.ufes.reserva_espacos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.ufes.reserva_espacos.dto.restricaodto.CadastroRestricaoReservaDTO;
import br.ufes.reserva_espacos.entity.RestricaoReserva;
import br.ufes.reserva_espacos.service.RestricaoReservaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/restricoes-reserva")
public class RestricaoReservaController {

    private final RestricaoReservaService restricaoService;

    public RestricaoReservaController(RestricaoReservaService restricaoService) {
        this.restricaoService = restricaoService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<RestricaoReserva> cadastrar(@Valid @RequestBody CadastroRestricaoReservaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restricaoService.cadastrar(dto));
    }

    @GetMapping
    public List<RestricaoReserva> listar() {
        return restricaoService.listar();
    }

    @GetMapping("/tipo-espaco/{idTipoEspaco}")
    public List<RestricaoReserva> listarPorTipoEspaco(@PathVariable Integer idTipoEspaco) {
        return restricaoService.listarPorTipoEspaco(idTipoEspaco);
    }

    @GetMapping("/tipo-espaco/{idTipoEspaco}/ativas")
    public List<RestricaoReserva> listarAtivasPorTipoEspaco(@PathVariable Integer idTipoEspaco) {
        return restricaoService.listarAtivasPorTipoEspaco(idTipoEspaco);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public RestricaoReserva atualizar(@PathVariable Integer id, @Valid @RequestBody CadastroRestricaoReservaDTO dto) {
        return restricaoService.atualizar(id, dto);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public RestricaoReserva alterarStatus(@PathVariable Integer id, @RequestParam boolean ativa) {
        return restricaoService.alterarStatus(id, ativa);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        restricaoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
