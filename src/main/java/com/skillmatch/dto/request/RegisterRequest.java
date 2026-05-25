package com.skillmatch.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {
    @Email @NotBlank
    private String email;

    @NotBlank @Size(min = 8)
    @jakarta.validation.constraints.Pattern(regexp = "^(?=.*[A-Z])(?=.*[0-9]).{8,}$",
            message = "La contraseña debe tener mínimo 8 caracteres, 1 mayúscula y 1 número")
    private String password;

    @NotBlank
    private String nombre;

    @NotBlank
    private String apellido;

    @NotBlank
    private String tipo;

    private String ruc;

    private String razonSocial;

    private String sector;

    private String tamano;

    private String descripcion;

    private String web;
}
