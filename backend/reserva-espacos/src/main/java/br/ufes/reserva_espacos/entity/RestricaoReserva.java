package br.ufes.reserva_espacos.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "restricaoreserva")
public class RestricaoReserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idrestricao", nullable = false)
    private Integer idRestricao;

    @ManyToOne
    @JoinColumn(name = "idtipoespaco", nullable = false)
    private TipoEspaco tipoEspaco;

    @Column(name = "descricao", nullable = false, length = 255)
    private String descricao;

    @Column(name = "finalidadepermitida", length = 255)
    private String finalidadePermitida;

    @Column(name = "ativa", nullable = false)
    private Boolean ativa = true;

    @ManyToMany
    @JoinTable(
        name = "restricao_tipodoc",
        joinColumns = @JoinColumn(name = "idrestricao"),
        inverseJoinColumns = @JoinColumn(name = "idtipodoc")
    )
    private List<TipoDoc> tiposDocumentosObrigatorios = new ArrayList<>();

    public RestricaoReserva() {
    }

    public Integer getIdRestricao() {
        return idRestricao;
    }

    public void setIdRestricao(Integer idRestricao) {
        this.idRestricao = idRestricao;
    }

    public TipoEspaco getTipoEspaco() {
        return tipoEspaco;
    }

    public void setTipoEspaco(TipoEspaco tipoEspaco) {
        this.tipoEspaco = tipoEspaco;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getFinalidadePermitida() {
        return finalidadePermitida;
    }

    public void setFinalidadePermitida(String finalidadePermitida) {
        this.finalidadePermitida = finalidadePermitida;
    }

    public Boolean getAtiva() {
        return ativa;
    }

    public void setAtiva(Boolean ativa) {
        this.ativa = ativa;
    }

    public List<TipoDoc> getTiposDocumentosObrigatorios() {
        return tiposDocumentosObrigatorios;
    }

    public void setTiposDocumentosObrigatorios(List<TipoDoc> tiposDocumentosObrigatorios) {
        this.tiposDocumentosObrigatorios = tiposDocumentosObrigatorios;
    }
}
