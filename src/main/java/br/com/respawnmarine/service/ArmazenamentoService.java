package br.com.respawnmarine.service;

import br.com.respawnmarine.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;
import java.util.UUID;

/** Guarda arquivos em disco. Pastas: "privado" (validação) e "publico" (timeline). */
@Service
public class ArmazenamentoService {

    private static final Set<String> TIPOS = Set.of("image/jpeg", "image/png");
    private static final long TAMANHO_MAXIMO = 5L * 1024 * 1024;

    private final Path raiz;

    public ArmazenamentoService(@Value("${respawn.armazenamento.diretorio}") String diretorio) {
        this.raiz = Paths.get(diretorio).toAbsolutePath().normalize();
    }

    public void validar(MultipartFile f) {
        if (f == null || f.isEmpty()) throw ApiException.regra("Foto obrigatória");
        if (!TIPOS.contains(f.getContentType())) throw ApiException.regra("Formato inválido: use JPEG ou PNG");
        if (f.getSize() > TAMANHO_MAXIMO) throw ApiException.regra("Foto maior que 5 MB");
    }

    public String salvar(MultipartFile f, String pasta) {
        validar(f);
        String ext = "image/png".equals(f.getContentType()) ? ".png" : ".jpg";
        try {
            Path dir = raiz.resolve(pasta);
            Files.createDirectories(dir);
            Path destino = dir.resolve(UUID.randomUUID() + ext);
            try (InputStream in = f.getInputStream()) {
                Files.copy(in, destino);
            }
            return raiz.relativize(destino).toString();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public String sha256(MultipartFile f) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(f.getBytes()));
        } catch (NoSuchAlgorithmException | IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Remove um arquivo guardado (ignora se já não existir ou se o caminho sair da pasta raiz). */
    public void apagar(String caminhoRelativo) {
        try {
            Path p = raiz.resolve(caminhoRelativo).normalize();
            if (p.startsWith(raiz)) Files.deleteIfExists(p);
        } catch (IOException ignorado) {
            // arquivo órfão não impede a exclusão da publicação
        }
    }

    public Resource carregar(String caminhoRelativo) {
        Path p = raiz.resolve(caminhoRelativo).normalize();
        if (!p.startsWith(raiz) || !Files.exists(p)) {
            throw ApiException.naoEncontrado("Arquivo não encontrado");
        }
        return new FileSystemResource(p);
    }
}
