package br.ufes.reserva_espacos.dto.restricaodto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CadastroRestricaoReservaDTO {

    @NotNull(message = "Tipo de espaço é obrigatório")
    private Integer idTipoEspaco;

    @NotBlank(message = "Descrição é obrigatória")
    private String descricao;

    private String finalidadePermitida;

    private Boolean ativa = true;

    private List<Integer> idsTiposDocumentos;

    public Integer getIdTipoEspaco() {
        return idTipoEspaco;
    }

    public void setIdTipoEspaco(Integer idTipoEspaco) {
        this.idTipoEspaco = idTipoEspaco;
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

    public List<Integer> getIdsTiposDocumentos() {
        return idsTiposDocumentos;
    }

    public void setIdsTiposDocumentos(List<Integer> idsTiposDocumentos) {
        this.idsTiposDocumentos = idsTiposDocumentos;
    }
}
