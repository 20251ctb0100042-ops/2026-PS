
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class ImagemLivro {

    public static String salvar(
            Path origem, int idLivro)
            throws IOException {

        // Verifica se o arquivo existe
        if (!Files.exists(origem)) {
            throw new IOException(
                "Arquivo não encontrado."
            );
        }

        // Verifica o tamanho máximo de 5 MB
        if (Files.size(origem) > 5 * 1024 * 1024) {
            throw new IOException(
                "A imagem deve ter até 5 MB."
            );
        }

        // Lê a imagem
        BufferedImage imagem =
            ImageIO.read(origem.toFile());

        if (imagem == null) {
            throw new IOException(
                "Arquivo de imagem inválido."
            );
        }

        // Cria um nome único para a imagem
        String nome = idLivro + "-" +
            UUID.randomUUID() + ".png";

        // Cria a pasta onde as capas serão salvas
        Path pasta = Path.of(
            "imagens", "livros"
        );

        Files.createDirectories(pasta);

        // Define o destino da imagem
        Path destino = pasta.resolve(nome);

        // Salva a imagem no formato PNG
        if (!ImageIO.write(
                imagem, "png", destino.toFile())) {

            throw new IOException(
                "Não foi possível salvar a imagem."
            );
        }

        // Retorna o caminho relativo
        return destino.toString()
            .replace('\\', '/');
    }
}
