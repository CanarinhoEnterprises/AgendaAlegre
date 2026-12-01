package br.ufes.reserva_espacos.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.reserva_espacos.dto.relatoriodto.IndicadoresDTO;
import br.ufes.reserva_espacos.entity.Avaliacao;
import br.ufes.reserva_espacos.entity.RelatorioUtilizacao;
import br.ufes.reserva_espacos.entity.Reserva;
import br.ufes.reserva_espacos.enums.StatusReserva;
import br.ufes.reserva_espacos.repositories.AvaliacaoRepository;
import br.ufes.reserva_espacos.repositories.RelatorioUtilizacaoRepository;
import br.ufes.reserva_espacos.repositories.ReservaRepository;

@Service
public class RelatorioService {

    private final ReservaRepository reservaRepository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final RelatorioUtilizacaoRepository relatorioRepository;

    public RelatorioService(ReservaRepository reservaRepository,
                            AvaliacaoRepository avaliacaoRepository,
                            RelatorioUtilizacaoRepository relatorioRepository) {
        this.reservaRepository = reservaRepository;
        this.avaliacaoRepository = avaliacaoRepository;
        this.relatorioRepository = relatorioRepository;
    }

    public IndicadoresDTO obterIndicadores(LocalDate inicio, LocalDate fim) {
        LocalDate dtFim = fim != null ? fim : LocalDate.now();
        LocalDate dtInicio = inicio != null ? inicio : dtFim.minusMonths(6);

        List<Reserva> reservasPeriodo = reservaRepository.findAll().stream()
                .filter(r -> r.getDtUso() != null
                        && !r.getDtUso().isBefore(dtInicio)
                        && !r.getDtUso().isAfter(dtFim))
                .toList();

        long totalAprovadas = reservasPeriodo.stream()
                .filter(r -> r.getStatus() == StatusReserva.APROVADA || r.getStatus() == StatusReserva.CONFIRMADA)
                .count();

        long totalRejeitadas = reservasPeriodo.stream()
                .filter(r -> r.getStatus() == StatusReserva.REJEITADA)
                .count();

        long totalParticipantes = reservasPeriodo.stream()
                .filter(r -> r.getStatus() == StatusReserva.APROVADA || r.getStatus() == StatusReserva.CONFIRMADA)
                .mapToLong(r -> r.getQtdPessoas() != null ? r.getQtdPessoas() : 0)
                .sum();

        List<Reserva> utilizacoes = reservasPeriodo.stream()
                .filter(r -> r.getStatus() == StatusReserva.APROVADA || r.getStatus() == StatusReserva.CONFIRMADA)
                .toList();

        List<Map<String, Object>> espacosMaisUtilizados = utilizacoes.stream()
                .filter(r -> r.getEspaco() != null)
                .collect(Collectors.groupingBy(r -> r.getEspaco().getNome()))
                .entrySet().stream()
                .map(e -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("espaco", e.getKey());
                    item.put("totalReservas", e.getValue().size());
                    item.put("totalParticipantes", e.getValue().stream()
                            .mapToInt(r -> r.getQtdPessoas() != null ? r.getQtdPessoas() : 0).sum());
                    return item;
                })
                .sorted(Comparator.comparingInt((Map<String, Object> m) -> (Integer) m.get("totalReservas")).reversed())
                .toList();

        List<Map<String, Object>> categoriasMaisUtilizadas = utilizacoes.stream()
                .filter(r -> r.getEspaco() != null && r.getEspaco().getTipoEspaco() != null)
                .collect(Collectors.groupingBy(r -> r.getEspaco().getTipoEspaco().getNome(), Collectors.counting()))
                .entrySet().stream()
                .map(e -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("categoria", e.getKey());
                    item.put("totalReservas", e.getValue());
                    return item;
                })
                .sorted(Comparator.comparingLong((Map<String, Object> m) -> (Long) m.get("totalReservas")).reversed())
                .toList();

        List<Avaliacao> avaliacoes = avaliacaoRepository.findAll();
        List<Map<String, Object>> mediaAvaliacoes = avaliacoes.stream()
                .filter(a -> a.getReserva() != null && a.getReserva().getEspaco() != null)
                .collect(Collectors.groupingBy(a -> a.getReserva().getEspaco().getNome()))
                .entrySet().stream()
                .map(e -> {
                    double media = e.getValue().stream()
                            .mapToInt(a -> a.getNota() != null ? a.getNota() : 0)
                            .average()
                            .orElse(0.0);
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("espaco", e.getKey());
                    item.put("media", Math.round(media * 100.0) / 100.0);
                    item.put("quantidadeAvaliacoes", e.getValue().size());
                    return item;
                })
                .toList();

        List<Map<String, Object>> ocupacao6Meses = new ArrayList<>();
        YearMonth mesAtual = YearMonth.from(LocalDate.now());
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = mesAtual.minusMonths(i);
            List<Reserva> doMes = reservaRepository.findAll().stream()
                    .filter(r -> r.getDtUso() != null && YearMonth.from(r.getDtUso()).equals(ym))
                    .filter(r -> r.getStatus() == StatusReserva.APROVADA || r.getStatus() == StatusReserva.CONFIRMADA)
                    .toList();
            int participantesMes = doMes.stream()
                    .mapToInt(r -> r.getQtdPessoas() != null ? r.getQtdPessoas() : 0).sum();

            Map<String, Object> ponto = new LinkedHashMap<>();
            ponto.put("mes", ym.toString());
            ponto.put("reservas", doMes.size());
            ponto.put("participantes", participantesMes);
            ocupacao6Meses.add(ponto);
        }

        IndicadoresDTO dto = new IndicadoresDTO();
        dto.setInicio(dtInicio);
        dto.setFim(dtFim);
        dto.setTotalReservas(reservasPeriodo.size());
        dto.setTotalAprovadas(totalAprovadas);
        dto.setTotalRejeitadas(totalRejeitadas);
        dto.setTotalParticipantesPrevistos(totalParticipantes);
        dto.setEspacosMaisUtilizados(espacosMaisUtilizados);
        dto.setCategoriasMaisUtilizadas(categoriasMaisUtilizadas);
        dto.setMediaAvaliacoesPorEspaco(mediaAvaliacoes);
        dto.setOcupacaoUltimos6Meses(ocupacao6Meses);
        return dto;
    }

    @Transactional
    public RelatorioUtilizacao gerarESalvarRelatorio(LocalDate inicio, LocalDate fim) {
        IndicadoresDTO indicadores = obterIndicadores(inicio, fim);

        RelatorioUtilizacao relatorio = new RelatorioUtilizacao();
        relatorio.setDtGeracao(LocalDateTime.now());
        relatorio.setDtInicio(indicadores.getInicio());
        relatorio.setDtFim(indicadores.getFim());
        relatorio.setTotalReservas(indicadores.getTotalReservas());
        relatorio.setTotalAprovadas(indicadores.getTotalAprovadas());
        relatorio.setTotalRejeitadas(indicadores.getTotalRejeitadas());
        relatorio.setTotalParticipantes(indicadores.getTotalParticipantesPrevistos());

        relatorio.setResumoJson(
                "{\"espacosMaisUtilizados\":" + indicadores.getEspacosMaisUtilizados().size()
                + ",\"categoriasMaisUtilizadas\":" + indicadores.getCategoriasMaisUtilizadas().size()
                + ",\"mediaAvaliacoesPorEspaco\":" + indicadores.getMediaAvaliacoesPorEspaco().size()
                + "}");

        return relatorioRepository.save(relatorio);
    }

    public List<RelatorioUtilizacao> listarRelatorios() {
        return relatorioRepository.findAllByOrderByDtGeracaoDesc();
    }
}
