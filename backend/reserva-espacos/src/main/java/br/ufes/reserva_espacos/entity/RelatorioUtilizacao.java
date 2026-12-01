package br.ufes.reserva_espacos.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "relatorioutilizacao")
public class RelatorioUtilizacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idrelatorio", nullable = false)
    private Integer idRelatorio;

    @Column(name = "dtgeracao", nullable = false)
    private LocalDateTime dtGeracao;

    @Column(name = "dtinicio", nullable = false)
    private LocalDate dtInicio;

    @Column(name = "dtfim", nullable = false)
    private LocalDate dtFim;

    @Column(name = "totalreservas", nullable = false)
    private Long totalReservas;

    @Column(name = "totalaprovadas", nullable = false)
    private Long totalAprovadas;

    @Column(name = "totalrejeitadas", nullable = false)
    private Long totalRejeitadas;

    @Column(name = "totalparticipantes", nullable = false)
    private Long totalParticipantes;

    @Column(name = "resumojson", columnDefinition = "TEXT")
    private String resumoJson;

    public RelatorioUtilizacao() {
    }

    public Integer getIdRelatorio() {
        return idRelatorio;
    }

    public void setIdRelatorio(Integer idRelatorio) {
        this.idRelatorio = idRelatorio;
    }

    public LocalDateTime getDtGeracao() {
        return dtGeracao;
    }

    public void setDtGeracao(LocalDateTime dtGeracao) {
        this.dtGeracao = dtGeracao;
    }

    public LocalDate getDtInicio() {
        return dtInicio;
    }

    public void setDtInicio(LocalDate dtInicio) {
        this.dtInicio = dtInicio;
    }

    public LocalDate getDtFim() {
        return dtFim;
    }

    public void setDtFim(LocalDate dtFim) {
        this.dtFim = dtFim;
    }

    public Long getTotalReservas() {
        return totalReservas;
    }

    public void setTotalReservas(Long totalReservas) {
        this.totalReservas = totalReservas;
    }

    public Long getTotalAprovadas() {
        return totalAprovadas;
    }

    public void setTotalAprovadas(Long totalAprovadas) {
        this.totalAprovadas = totalAprovadas;
    }

    public Long getTotalRejeitadas() {
        return totalRejeitadas;
    }

    public void setTotalRejeitadas(Long totalRejeitadas) {
        this.totalRejeitadas = totalRejeitadas;
    }

    public Long getTotalParticipantes() {
        return totalParticipantes;
    }

    public void setTotalParticipantes(Long totalParticipantes) {
        this.totalParticipantes = totalParticipantes;
    }

    public String getResumoJson() {
        return resumoJson;
    }

    public void setResumoJson(String resumoJson) {
        this.resumoJson = resumoJson;
    }
}
