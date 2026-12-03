/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.controllers;
import com.mycompany.cineluciernaga.dto.RegistroForm;
import com.mycompany.cineluciernaga.service.ReglaNegocioException;
import com.mycompany.cineluciernaga.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
/**
 *
 * @author brene
 */
@Controller
@RequiredArgsConstructor
public class AutenticacionController {
     private final UsuarioService usuarioService;

    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }

    @GetMapping("/acceso_denegado")
    public String mostrarAccesoDenegado() {
        return "acceso_denegado";
    }

    @GetMapping("/registro")
    public String mostrarRegistro(Model modelo) {
        modelo.addAttribute("registroForm", new RegistroForm());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("registroForm") RegistroForm formulario,
                            BindingResult resultado,
                            Model modelo,
                            RedirectAttributes atributos) {
        if (!resultado.hasFieldErrors("clave")
                && !Objects.equals(formulario.getClave(), formulario.getConfirmarClave())) {
            resultado.rejectValue("confirmarClave", "clave.noCoincide", "Las contraseñas no coinciden");
        }
        if (resultado.hasErrors()) {
            return "registro";
        }

        try {
            usuarioService.registrarPublico(formulario.getNombre(), formulario.getEmail(), formulario.getClave());
        } catch (ReglaNegocioException ex) {
            modelo.addAttribute("mensajeError", ex.getMessage());
            return "registro";
        }

        atributos.addFlashAttribute("mensajeExito", "Cuenta creada correctamente. Ya puede iniciar sesión.");
        return "redirect:/login";
    }
}
