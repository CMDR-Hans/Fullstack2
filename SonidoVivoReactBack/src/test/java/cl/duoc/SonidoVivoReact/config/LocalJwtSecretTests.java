package cl.duoc.SonidoVivoReact.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.env.MockEnvironment;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocalJwtSecretTests {

    @TempDir
    Path tempDirectory;

    @Test
    void createsAndReusesASecretWithAtLeast32RandomBytes() throws Exception {
        Path secretFile = tempDirectory.resolve("jwt-secret.txt");

        String firstSecret = LocalJwtSecret.loadOrCreate(secretFile);
        String secondSecret = LocalJwtSecret.loadOrCreate(secretFile);

        assertThat(Base64.getDecoder().decode(firstSecret)).hasSize(32);
        assertThat(secondSecret).isEqualTo(firstSecret);
        assertThat(Files.readString(secretFile)).isEqualTo(firstSecret);
    }

    @Test
    void requiresAnExplicitSecretOutsideTheLocalProfile() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("prod");

        assertThatThrownBy(() -> new SecurityConfig().jwtSecretKey("", environment))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET debe configurarse");
    }
}
