package cl.corpaliv.alba;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record Contacto(
    String id,
    @NotBlank String nombre,
    @NotBlank @Email String correo,
    @NotBlank @Pattern(regexp = "^\\+?[0-9][0-9 ()-]{6,18}$") String telefono
) {}
