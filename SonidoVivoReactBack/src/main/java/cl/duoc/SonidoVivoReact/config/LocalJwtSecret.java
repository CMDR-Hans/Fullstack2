package cl.duoc.SonidoVivoReact.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.SecureRandom;
import java.util.Base64;

final class LocalJwtSecret {

    private LocalJwtSecret() {
    }

    static String loadOrCreate() {
        String localAppData = System.getenv("LOCALAPPDATA");
        Path baseDirectory = localAppData == null || localAppData.isBlank()
                ? Path.of(System.getProperty("user.home"), ".sonidovivo")
                : Path.of(localAppData, "SonidoVivo");
        return loadOrCreate(baseDirectory.resolve("jwt-secret.txt"));
    }

    static String loadOrCreate(Path secretFile) {
        try {
            if (Files.exists(secretFile)) {
                return Files.readString(secretFile, StandardCharsets.US_ASCII).trim();
            }

            Files.createDirectories(secretFile.getParent());
            byte[] secretBytes = new byte[32];
            new SecureRandom().nextBytes(secretBytes);
            String secret = Base64.getEncoder().encodeToString(secretBytes);

            try {
                Files.writeString(secretFile, secret, StandardCharsets.US_ASCII,
                        StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
                return secret;
            } catch (FileAlreadyExistsException exception) {
                return Files.readString(secretFile, StandardCharsets.US_ASCII).trim();
            }
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo leer o guardar la clave JWT local.", exception);
        }
    }
}
