/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
/**
 *
 * @author brene
 */
@Getter
@Setter
public class UsuarioAdminForm {
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150, message = "Máximo 150 caracteres")
    private String nombre;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingrese un correo con formato válido")
    @Size(max = 200, message = "Máximo 200 caracteres")
    private String email;

    // Obligatoria al crear. Al editar, si queda vacía se conserva la actual.
    @Size(max = 72, message = "Máximo 72 caracteres")
    private String clave;

    @NotNull(message = "Seleccione un rol")
    private Long rolId;
}
