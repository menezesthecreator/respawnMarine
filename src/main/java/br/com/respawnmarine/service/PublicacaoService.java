package br.com.respawnmarine.service;

import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;
import br.com.respawnmarine.dto.response.ComentarioResponse;
import br.com.respawnmarine.dto.response.PublicacaoResponse;
import br.com.respawnmarine.exception.ApiException;
import br.com.respawnmarine.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * RF08: publicação opcional (1 foto ou álbum de até 5), independente da foto privada.
 * RF10: o autor vê e exclui as próprias publicações no perfil; qualquer usuário curte e comenta.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PublicacaoService {

    public static final int MAX_FOTOS = 5;

    private final PublicacaoRepository publicacoes;
    private final FotoPublicacaoRepository fotosRepo;
    private final CurtidaRepository curtidas;
    private final ComentarioRepository comentarios;
    private final AcaoService acaoService;
    private final ArmazenamentoService armazenamento;

    public PublicacaoResponse publicar(Usuario autor, Long acaoId, String legenda, List<MultipartFile> fotos) {
        AcaoLimpeza a = acaoService.buscarEntidade(acaoId);
        if (!acaoService.participaAtivamente(autor.getId(), acaoId)) {
            throw ApiException.proibido("Somente participantes da ação podem publicar");
        }
        if (fotos == null || fotos.isEmpty()) throw ApiException.regra("Envie ao menos uma foto");
        if (fotos.size() > MAX_FOTOS) throw ApiException.regra("O álbum pode ter no máximo " + MAX_FOTOS + " fotos");
        fotos.forEach(armazenamento::validar);   // valida tudo antes de gravar qualquer arquivo

        Publicacao p = new Publicacao();
        p.setAutor(autor);
        p.setAcao(a);
        p.setLegenda(legenda == null || legenda.isBlank() ? null : legenda.trim());
        p.setTipo(fotos.size() == 1 ? TipoPublicacao.FOTO : TipoPublicacao.ALBUM);
        for (int i = 0; i < fotos.size(); i++) {
            FotoPublicacao f = new FotoPublicacao();
            f.setPublicacao(p);
            f.setOrdem(i + 1);
            f.setArquivo(armazenamento.salvar(fotos.get(i), "publico"));
            p.getFotos().add(f);
        }
        return resposta(publicacoes.save(p), autor);
    }

    @Transactional(readOnly = true)
    public List<PublicacaoResponse> timeline(Usuario usuario, int pagina, int tamanho) {
        int t = Math.min(Math.max(tamanho, 1), 50);
        return publicacoes.findAllByOrderByDataPublicacaoDesc(PageRequest.of(Math.max(pagina, 0), t))
                .stream().map(p -> resposta(p, usuario)).toList();
    }

    /** RF10: publicações do próprio usuário (aparecem no perfil). */
    @Transactional(readOnly = true)
    public List<PublicacaoResponse> minhas(Usuario usuario) {
        return publicacoes.findByAutorIdOrderByDataPublicacaoDesc(usuario.getId())
                .stream().map(p -> resposta(p, usuario)).toList();
    }

    /** RF10: só o autor exclui. Remove comentários, curtidas, registros das fotos e os arquivos. */
    public void excluir(Usuario usuario, Long publicacaoId) {
        Publicacao p = buscar(publicacaoId);
        if (!p.podeSerExcluidoPor(usuario)) {
            throw ApiException.proibido("Somente o autor pode excluir a publicação");
        }
        List<String> arquivos = p.getFotos().stream().map(FotoPublicacao::getArquivo).toList();
        comentarios.deleteByPublicacaoId(publicacaoId);
        curtidas.deleteByPublicacaoId(publicacaoId);
        publicacoes.delete(p);
        publicacoes.flush();
        // Os arquivos só são apagados se a exclusão no banco for confirmada.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() { arquivos.forEach(armazenamento::apagar); }
        });
    }

    /** RF10: curtir e descurtir (alterna). Uma curtida por usuário em cada publicação. */
    public PublicacaoResponse alternarCurtida(Usuario usuario, Long publicacaoId) {
        Publicacao p = buscar(publicacaoId);
        var existente = curtidas.findByPublicacaoIdAndUsuarioId(publicacaoId, usuario.getId());
        if (existente.isPresent()) {
            curtidas.delete(existente.get());
            curtidas.flush();
        } else {
            Curtida c = new Curtida();
            c.setPublicacao(p);
            c.setUsuario(usuario);
            curtidas.save(c);
        }
        return resposta(p, usuario);
    }

    public PublicacaoResponse comentar(Usuario usuario, Long publicacaoId, String texto) {
        Publicacao p = buscar(publicacaoId);
        String limpo = texto == null ? "" : texto.trim();
        if (limpo.isEmpty()) throw ApiException.regra("Escreva o comentário");
        if (limpo.length() > 500) throw ApiException.regra("O comentário pode ter no máximo 500 caracteres");
        Comentario c = new Comentario();
        c.setPublicacao(p);
        c.setUsuario(usuario);
        c.setTexto(limpo);
        comentarios.save(c);
        return resposta(p, usuario);
    }

    /** RF10: o autor do comentário ou o autor da publicação pode excluir o comentário. */
    public PublicacaoResponse excluirComentario(Usuario usuario, Long comentarioId) {
        Comentario c = comentarios.findById(comentarioId)
                .orElseThrow(() -> ApiException.naoEncontrado("Comentário não encontrado"));
        Publicacao p = c.getPublicacao();
        if (!c.podeSerExcluidoPor(usuario)) {
            throw ApiException.proibido("Você não pode excluir este comentário");
        }
        comentarios.delete(c);
        comentarios.flush();
        return resposta(p, usuario);
    }

    /** PATCH: o autor altera só a legenda da publicação. */
    public PublicacaoResponse editarLegenda(Usuario usuario, Long publicacaoId, String legenda) {
        Publicacao p = buscar(publicacaoId);
        if (!p.getAutor().getId().equals(usuario.getId())) {
            throw ApiException.proibido("Somente o autor pode editar a publicação");
        }
        p.setLegenda(legenda == null || legenda.isBlank() ? null : legenda.trim());
        return resposta(p, usuario);
    }

    /** PUT: só o autor do comentário pode editá-lo. */
    public PublicacaoResponse editarComentario(Usuario usuario, Long comentarioId, String texto) {
        Comentario c = comentarios.findById(comentarioId)
                .orElseThrow(() -> ApiException.naoEncontrado("Comentário não encontrado"));
        if (!c.ehDo(usuario)) throw ApiException.proibido("Somente o autor pode editar o comentário");
        String limpo = texto == null ? "" : texto.trim();
        if (limpo.isEmpty()) throw ApiException.regra("Escreva o comentário");
        if (limpo.length() > 500) throw ApiException.regra("O comentário pode ter no máximo 500 caracteres");
        c.setTexto(limpo);
        return resposta(c.getPublicacao(), usuario);
    }

    @Transactional(readOnly = true)
    public Resource carregarFoto(Long fotoId) {
        FotoPublicacao f = fotosRepo.findById(fotoId)
                .orElseThrow(() -> ApiException.naoEncontrado("Foto não encontrada"));
        return armazenamento.carregar(f.getArquivo());
    }

    // ---- auxiliares ----
    private Publicacao buscar(Long id) {
        return publicacoes.findById(id).orElseThrow(() -> ApiException.naoEncontrado("Publicação não encontrada"));
    }

    private PublicacaoResponse resposta(Publicacao p, Usuario viewer) {
        List<ComentarioResponse> lista = comentarios.findByPublicacaoIdOrderByIdAsc(p.getId()).stream()
                .map(c -> new ComentarioResponse(c.getId(), c.getUsuario().getId(), c.getUsuario().getNome(),
                        c.getTexto(), c.getCriadaEm(), c.podeSerExcluidoPor(viewer), c.ehDo(viewer)))
                .toList();
        return new PublicacaoResponse(p.getId(), p.getAutor().getId(), p.getAutor().getNome(),
                p.getAcao().getId(), p.getTipo(), p.getLegenda(), p.getDataPublicacao(),
                p.getFotos().stream().map(FotoPublicacao::getId).toList(),
                curtidas.countByPublicacaoId(p.getId()),
                curtidas.existsByPublicacaoIdAndUsuarioId(p.getId(), viewer.getId()),
                p.getAutor().getId().equals(viewer.getId()), lista);
    }
}
