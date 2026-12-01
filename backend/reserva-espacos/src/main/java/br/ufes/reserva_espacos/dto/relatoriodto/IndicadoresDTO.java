package br.ufes.reserva_espacos.dto.relatoriodto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class IndicadoresDTO {

    private LocalDate inicio;
    private LocalDate fim;
    private long totalReservas;
    private long totalAprovadas;
    private long totalRejeitadas;
    private long totalParticipantesPrevistos;
    private List<Map<String, Object>> espacosMaisUtilizados;
    private List<Map<String, Object>> categoriasMaisUtilizadas;
    private List<Map<String, Object>> mediaAvaliacoesPorEspaco;
    private List<Map<String, Object>> ocupacaoUltimos6Meses;

    public LocalDate getInicio() {
        return inicio;
    }

    public void setInicio(LocalDate inicio) {
        this.inicio = inicio;
    }

    public LocalDate getFim() {
        return fim;
    }

    public void setFim(LocalDate fim) {
        this.fim = fim;
    }

    public long getTotalReservas() {
        return totalReservas;
    }

    public void setTotalReservas(long totalReservas) {
        this.totalReservas = totalReservas;
    }

    public long getTotalAprovadas() {
        return totalAprovadas;
    }

    public void setTotalAprovadas(long totalAprovadas) {
        this.totalAprovadas = totalAprovadas;
    }

    public long getTotalRejeitadas() {
        return totalRejeitadas;
    }

    public void setTotalRejeitadas(long totalRejeitadas) {
        this.totalRejeitadas = totalRejeitadas;
    }

    public long getTotalParticipantesPrevistos() {
        return totalParticipantesPrevistos;
    }

    public void setTotalParticipantesPrevistos(long totalParticipantesPrevistos) {
        this.totalParticipantesPrevistos = totalParticipantesPrevistos;
    }

    public List<Map<String, Object>> getEspacosMaisUtilizados() {
        return espacosMaisUtilizados;
    }

    public void setEspacosMaisUtilizados(List<Map<String, Object>> espacosMaisUtilizados) {
        this.espacosMaisUtilizados = espacosMaisUtilizados;
    }

    public List<Map<String, Object>> getCategoriasMaisUtilizadas() {
        return categoriasMaisUtilizadas;
    }

    public void setCategoriasMaisUtilizadas(List<Map<String, Object>> categoriasMaisUtilizadas) {
        this.categoriasMaisUtilizadas = categoriasMaisUtilizadas;
    }

    public List<Map<String, Object>> getMediaAvaliacoesPorEspaco() {
        return mediaAvaliacoesPorEspaco;
    }

    public void setMediaAvaliacoesPorEspaco(List<Map<String, Object>> mediaAvaliacoesPorEspaco) {
        this.mediaAvaliacoesPorEspaco = mediaAvaliacoesPorEspaco;
    }

    public List<Map<String, Object>> getOcupacaoUltimos6Meses() {
        return ocupacaoUltimos6Meses;
    }

    public void setOcupacaoUltimos6Meses(List<Map<String, Object>> ocupacaoUltimos6Meses) {
        this.ocupacaoUltimos6Meses = ocupacaoUltimos6Meses;
    }
}
