package br.ufes.reserva_espacos.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.reserva_espacos.dto.restricaodto.CadastroRestricaoReservaDTO;
import br.ufes.reserva_espacos.entity.Pendencia;
import br.ufes.reserva_espacos.entity.Reserva;
import br.ufes.reserva_espacos.entity.RestricaoReserva;
import br.ufes.reserva_espacos.entity.TipoDoc;
import br.ufes.reserva_espacos.entity.TipoEspaco;
import br.ufes.reserva_espacos.enums.StatusPendencia;
import br.ufes.reserva_espacos.enums.StatusReserva;
import br.ufes.reserva_espacos.enums.TipoPendencia;
import br.ufes.reserva_espacos.repositories.PendenciaRepository;
import br.ufes.reserva_espacos.repositories.ReservaRepository;
import br.ufes.reserva_espacos.repositories.RestricaoReservaRepository;
import br.ufes.reserva_espacos.repositories.TipoDocRepository;
import br.ufes.reserva_espacos.repositories.TipoEspacoRepository;

@Service
public class RestricaoReservaService {

    private final RestricaoReservaRepository restricaoRepository;
    private final TipoEspacoRepository tipoEspacoRepository;
    private final TipoDocRepository tipoDocRepository;
    private final PendenciaRepository pendenciaRepository;
    private final ReservaRepository reservaRepository;

    public RestricaoReservaService(RestricaoReservaRepository restricaoRepository,
                                   TipoEspacoRepository tipoEspacoRepository,
                                   TipoDocRepository tipoDocRepository,
                                   PendenciaRepository pendenciaRepository,
                                   ReservaRepository reservaRepository) {
        this.restricaoRepository = restricaoRepository;
        this.tipoEspacoRepository = tipoEspacoRepository;
        this.tipoDocRepository = tipoDocRepository;
        this.pendenciaRepository = pendenciaRepository;
        this.reservaRepository = reservaRepository;
    }

    @Transactional
    public RestricaoReserva cadastrar(CadastroRestricaoReservaDTO dto) {
        RestricaoReserva restricao = new RestricaoReserva();
        preencherRestricao(restricao, dto);
        return restricaoRepository.save(restricao);
    }

    @Transactional
    public RestricaoReserva atualizar(Integer id, CadastroRestricaoReservaDTO dto) {
        RestricaoReserva restricao = buscarPorId(id);
        preencherRestricao(restricao, dto);
        return restricaoRepository.save(restricao);
    }

    @Transactional
    public RestricaoReserva alterarStatus(Integer id, boolean ativa) {
        RestricaoReserva restricao = buscarPorId(id);
        restricao.setAtiva(ativa);
        return restricaoRepository.save(restricao);
    }

    public List<RestricaoReserva> listar() {
        return restricaoRepository.findAll();
    }

    public List<RestricaoReserva> listarPorTipoEspaco(Integer idTipoEspaco) {
        return restricaoRepository.findByTipoEspaco_IdTipoEspaco(idTipoEspaco);
    }

    public List<RestricaoReserva> listarAtivasPorTipoEspaco(Integer idTipoEspaco) {
        return restricaoRepository.findByTipoEspaco_IdTipoEspacoAndAtivaTrue(idTipoEspaco);
    }

    public RestricaoReserva buscarPorId(Integer id) {
        return restricaoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restrição de reserva não encontrada."));
    }

    @Transactional
    public void excluir(Integer id) {
        if (!restricaoRepository.existsById(id)) {
            throw new RuntimeException("Restrição de reserva não encontrada.");
        }
        restricaoRepository.deleteById(id);
    }

    @Transactional
    public void aplicarRestricoesNaReserva(Reserva reserva) {
        if (reserva.getEspaco() == null || reserva.getEspaco().getTipoEspaco() == null) {
            return;
        }

        Integer idTipoEspaco = reserva.getEspaco().getTipoEspaco().getIdTipoEspaco();
        List<RestricaoReserva> ativas = restricaoRepository.findByTipoEspaco_IdTipoEspacoAndAtivaTrue(idTipoEspaco);
        if (ativas.isEmpty()) {
            return;
        }

        Map<Integer, TipoDoc> docsObrigatorios = new LinkedHashMap<>();
        for (RestricaoReserva restricao : ativas) {
            String finalidadePermitida = restricao.getFinalidadePermitida();
            if (finalidadePermitida != null && !finalidadePermitida.isBlank()) {
                if (reserva.getFinalidade() == null
                        || !reserva.getFinalidade().trim().equalsIgnoreCase(finalidadePermitida.trim())) {
                    throw new RuntimeException(
                            "A finalidade da reserva não atende à restrição do tipo de espaço. Finalidade permitida: "
                                    + finalidadePermitida);
                }
            }

            if (restricao.getTiposDocumentosObrigatorios() != null) {
                for (TipoDoc doc : restricao.getTiposDocumentosObrigatorios()) {
                    docsObrigatorios.putIfAbsent(doc.getIdTipoDoc(), doc);
                }
            }
        }

        if (!docsObrigatorios.isEmpty()) {
            reserva.setStatus(StatusReserva.DOCUMENTOS_PENDENTES);
            reservaRepository.save(reserva);

            for (TipoDoc doc : docsObrigatorios.values()) {
                Pendencia pendencia = new Pendencia();
                pendencia.setReserva(reserva);
                pendencia.setTipoDoc(doc);
                pendencia.setTipo(TipoPendencia.DOCUMENTO);
                pendencia.setStatus(StatusPendencia.ABERTA);
                pendencia.setDtCriacao(LocalDateTime.now());
                pendencia.setDescricao("Envio obrigatório do documento: " + doc.getNome());
                pendenciaRepository.save(pendencia);
            }
        }
    }

    private void preencherRestricao(RestricaoReserva restricao, CadastroRestricaoReservaDTO dto) {
        TipoEspaco tipoEspaco = tipoEspacoRepository.findById(dto.getIdTipoEspaco())
                .orElseThrow(() -> new RuntimeException("Tipo de espaço não encontrado."));

        List<TipoDoc> docs = new ArrayList<>();
        if (dto.getIdsTiposDocumentos() != null && !dto.getIdsTiposDocumentos().isEmpty()) {
            docs = tipoDocRepository.findAllById(dto.getIdsTiposDocumentos());
        }

        restricao.setTipoEspaco(tipoEspaco);
        restricao.setDescricao(dto.getDescricao());
        restricao.setFinalidadePermitida(dto.getFinalidadePermitida());
        restricao.setAtiva(dto.getAtiva() != null ? dto.getAtiva() : true);
        restricao.setTiposDocumentosObrigatorios(docs);
    }
}
