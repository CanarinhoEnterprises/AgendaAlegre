package br.ufes.reserva_espacos.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import br.ufes.reserva_espacos.dto.arquivodto.CadastroArquivoDTO;
import br.ufes.reserva_espacos.entity.Arquivo;
import br.ufes.reserva_espacos.entity.Pendencia;
import br.ufes.reserva_espacos.entity.TipoDoc;
import br.ufes.reserva_espacos.enums.StatusPendencia;
import br.ufes.reserva_espacos.repositories.ArquivoRepository;
import br.ufes.reserva_espacos.repositories.PendenciaRepository;
import br.ufes.reserva_espacos.repositories.TipoDocRepository;
import br.ufes.reserva_espacos.util.AesCriptoUtil;

@Service
public class ArquivoService {
    private static final long MAX_DOC_BYTES = 100L * 1024 * 1024;
    private static final Set<String> EXTENSOES_PERMITIDAS = Set.of("pdf", "jpg", "jpeg", "png", "webp", "gif");

    private final ArquivoRepository arquivoRepository;
    private final PendenciaRepository pendenciaRepository;
    private final TipoDocRepository tipoDocRepository;

    @Value("${app.storage.documentos-dir:./uploads/documentos}")
    private String documentosDir;

    @Value("${app.storage.aes-secret:AgendaAlegreAES256SecretKey2026!}")
    private String aesSecret;

    public ArquivoService(ArquivoRepository arquivoRepository, PendenciaRepository pendenciaRepository,
                          TipoDocRepository tipoDocRepository) {
        this.arquivoRepository = arquivoRepository;
        this.pendenciaRepository = pendenciaRepository;
        this.tipoDocRepository = tipoDocRepository;
    }

    public Arquivo upload(Integer idPendencia, Integer idTipoDoc, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Arquivo é obrigatório.");
        }
        if (file.getSize() > MAX_DOC_BYTES) {
            throw new RuntimeException("O documento deve ter no máximo 100 MB.");
        }

        String nomeOriginal = file.getOriginalFilename() != null ? file.getOriginalFilename() : "documento";
        String extensao = extrairExtensao(nomeOriginal);
        if (!EXTENSOES_PERMITIDAS.contains(extensao)) {
            throw new RuntimeException("Apenas documentos do tipo imagem ou PDF são permitidos.");
        }

        Pendencia pendencia = pendenciaRepository.findById(idPendencia)
                .orElseThrow(() -> new RuntimeException("Pendência não encontrada"));
        TipoDoc tipoDoc = tipoDocRepository.findById(idTipoDoc)
                .orElseThrow(() -> new RuntimeException("Tipo documento não encontrado"));

        try {
            Path diretorio = Paths.get(documentosDir).toAbsolutePath().normalize();
            Files.createDirectories(diretorio);

            String nomeArmazenado = UUID.randomUUID() + "." + extensao + ".enc";
            Path destino = diretorio.resolve(nomeArmazenado);

            byte[] criptografado = AesCriptoUtil.criptografar(file.getBytes(), aesSecret);
            Files.write(destino, criptografado);

            Arquivo arquivo = new Arquivo();
            arquivo.setPendencia(pendencia);
            arquivo.setTipoDoc(tipoDoc);
            arquivo.setNome(nomeOriginal);
            arquivo.setUrl(destino.toString());
            arquivo.setExtensao(extensao);
            arquivo.setTamanho(file.getSize());
            arquivo.setDtUpload(LocalDateTime.now());

            return arquivoRepository.save(arquivo);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao armazenar documento.", e);
        }
    }

    public byte[] baixarDescriptografado(Integer id) {
        Arquivo arquivo = arquivoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Arquivo não encontrado"));
        try {
            Path caminho = Paths.get(arquivo.getUrl());
            byte[] criptografado = Files.readAllBytes(caminho);
            return AesCriptoUtil.descriptografar(criptografado, aesSecret);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler documento armazenado.", e);
        }
    }

    private String extrairExtensao(String nomeArquivo) {
        int idx = nomeArquivo.lastIndexOf('.');
        if (idx < 0 || idx == nomeArquivo.length() - 1) {
            return "";
        }
        return nomeArquivo.substring(idx + 1).toLowerCase();
    }

    public Arquivo cadastrar(CadastroArquivoDTO dto) {
        validarArquivo(dto);

        Optional<Pendencia> pendencia = pendenciaRepository.findById(dto.getIdPendencia());
        if (pendencia.isEmpty()) {
            throw new RuntimeException("Pendência não encontrada");
        }

        if (pendencia.get().getStatus() != StatusPendencia.ABERTA) {
            throw new RuntimeException("Apenas pendências abertas podem receber documentos.");
        }

        Optional<TipoDoc> tipoDoc = tipoDocRepository.findById(dto.getIdTipoDoc());
        if (tipoDoc.isEmpty()) {
            throw new RuntimeException("Tipo documento não encontrado");
        }

        Arquivo arquivo = new Arquivo();
        arquivo.setPendencia(pendencia.get());
        arquivo.setTipoDoc(tipoDoc.get());
        arquivo.setNome(dto.getNome());
        arquivo.setUrl(dto.getUrl());
        arquivo.setExtensao(dto.getExtensao());
        arquivo.setTamanho(dto.getTamanho());
        arquivo.setDtUpload(LocalDateTime.now());

        return arquivoRepository.save(arquivo);
    }

    public List<Arquivo> listar() {
        return arquivoRepository.findAll();
    }

    public List<Arquivo> listarPorPendencia(Integer idPendencia) {
        return arquivoRepository.findByPendencia_IdPendenciaOrderByDtUploadDesc(idPendencia);
    }

    public List<Arquivo> listarPorTipoDoc(Integer idTipoDoc) {
        return arquivoRepository.findByTipoDoc_IdTipoDocOrderByDtUploadDesc(idTipoDoc);
    }

    public Optional<Arquivo> consultar(Integer id) {
        return arquivoRepository.findById(id);
    }

    public Arquivo atualizar(Integer id, CadastroArquivoDTO dto) {
        validarArquivo(dto);

        Optional<Arquivo> arquivo = arquivoRepository.findById(id);
        if (arquivo.isEmpty()) {
            throw new RuntimeException("Arquivo não encontrado");
        }

        Optional<Pendencia> pendencia = pendenciaRepository.findById(dto.getIdPendencia());
        if (pendencia.isEmpty()) {
            throw new RuntimeException("Pendência não encontrada");
        }

        if (pendencia.get().getStatus() != StatusPendencia.ABERTA) {
            throw new RuntimeException("Apenas pendências abertas podem receber documentos.");
        }

        Optional<TipoDoc> tipoDoc = tipoDocRepository.findById(dto.getIdTipoDoc());
        if (tipoDoc.isEmpty()) {
            throw new RuntimeException("Tipo documento não encontrado");
        }

        Arquivo arq = arquivo.get();
        arq.setPendencia(pendencia.get());
        arq.setTipoDoc(tipoDoc.get());
        arq.setNome(dto.getNome());
        arq.setUrl(dto.getUrl());
        arq.setExtensao(dto.getExtensao());
        arq.setTamanho(dto.getTamanho());

        return arquivoRepository.save(arq);
    }

    public void excluir(Integer id) {
        Optional<Arquivo> arquivo = arquivoRepository.findById(id);
        if (arquivo.isEmpty()) {
            throw new RuntimeException("Arquivo não encontrado");
        }
        arquivoRepository.deleteById(id);
    }

    private void validarArquivo(CadastroArquivoDTO dto) {
        if (dto.getIdPendencia() == null) {
            throw new RuntimeException("ID da pendência é obrigatório");
        }
        if (dto.getIdTipoDoc() == null) {
            throw new RuntimeException("ID do tipo documento é obrigatório");
        }
        if (dto.getNome() == null || dto.getNome().trim().isEmpty()) {
            throw new RuntimeException("Nome do arquivo é obrigatório");
        }
        if (dto.getUrl() == null || dto.getUrl().trim().isEmpty()) {
            throw new RuntimeException("URL do arquivo é obrigatória");
        }
        if (dto.getExtensao() == null || dto.getExtensao().trim().isEmpty()) {
            throw new RuntimeException("Extensão do arquivo é obrigatória");
        }
        if (dto.getTamanho() == null || dto.getTamanho() <= 0) {
            throw new RuntimeException("Tamanho do arquivo deve ser maior que 0");
        }
    }
}
