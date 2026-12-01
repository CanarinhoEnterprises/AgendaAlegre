package br.ufes.reserva_espacos.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufes.reserva_espacos.entity.RelatorioUtilizacao;

public interface RelatorioUtilizacaoRepository extends JpaRepository<RelatorioUtilizacao, Integer> {
    List<RelatorioUtilizacao> findAllByOrderByDtGeracaoDesc();
}
