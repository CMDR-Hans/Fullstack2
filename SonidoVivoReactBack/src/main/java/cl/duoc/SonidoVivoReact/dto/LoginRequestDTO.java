package cl.duoc.SonidoVivoReact.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginRequestDTO {

    @NotBlank
    @Email
    @Size(max = 254)
    private String email;

    @NotBlank
    private String password;
}
