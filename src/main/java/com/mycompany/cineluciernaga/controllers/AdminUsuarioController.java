/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.controllers;
import com.mycompany.cineluciernaga.domain.Rol;
import com.mycompany.cineluciernaga.domain.Usuario;
import com.mycompany.cineluciernaga.dto.UsuarioAdminForm;
import com.mycompany.cineluciernaga.service.ReglaNegocioException;
import com.mycompany.cineluciernaga.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
/**
 *
 * @author brene
 */

@Controller
@RequestMapping("/admin/usuarios")
@RequiredArgsConstructor
public class AdminUsuarioController {
     private final UsuarioService usuarioService;

    // Roles que se pueden elegir en el formulario.
    @ModelAttribute("roles")
    public List<Rol> cargarRoles() {
        return usuarioService.listarRoles();
    }

    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("usuarios", usuarioService.listar());
        return "admin/usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model modelo) {
        modelo.addAttribute("usuarioForm", new UsuarioAdminForm());
        return "admin/usuarios/formulario";
    }

    @GetMapping("/{id}")
    public String consultar(@PathVariable Long id, Model modelo, RedirectAttributes atributos) {
        try {
            modelo.addAttribute("usuario", usuarioService.obtener(id));
            return "admin/usuarios/detalle";
        } catch (ReglaNegocioException ex) {
            atributos.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/admin/usuarios";
        }
    }

    @GetMapping("/{id}/editar")
    public String mostrarFormularioEdicion(@PathVariable Long id, Model modelo, RedirectAttributes atributos) {
        try {
            Usuario usuario = usuarioService.obtener(id);
            UsuarioAdminForm formulario = new UsuarioAdminForm();
            formulario.setId(usuario.getId());
            formulario.setNombre(usuario.getNombre());
            formulario.setEmail(usuario.getEmail());
            formulario.setRolId(usuario.getRol().getId());
            modelo.addAttribute("usuarioForm", formulario);
            return "admin/usuarios/formulario";
        } catch (ReglaNegocioException ex) {
            atributos.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/admin/usuarios";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("usuarioForm") UsuarioAdminForm formulario,
                          BindingResult resultado,
                          Model modelo,
                          RedirectAttributes atributos) {
        if (resultado.hasErrors()) {
            return "admin/usuarios/formulario";
        }

        Usuario datos = new Usuario();
        datos.setNombre(formulario.getNombre());
        datos.setEmail(formulario.getEmail());

        try {
            if (formulario.getId() == null) {
                usuarioService.crear(datos, formulario.getClave(), formulario.getRolId());
            } else {
                usuarioService.actualizar(formulario.getId(), datos, formulario.getClave(), formulario.getRolId());
            }
        } catch (ReglaNegocioException ex) {
            modelo.addAttribute("mensajeError", ex.getMessage());
            return "admin/usuarios/formulario";
        }

        atributos.addFlashAttribute("mensajeExito", "El usuario se guardó correctamente.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id,
                                @RequestParam boolean activo,
                                Authentication autenticacion,
                                RedirectAttributes atributos) {
        try {
            usuarioService.cambiarEstado(id, activo, autenticacion.getName());
            atributos.addFlashAttribute("mensajeExito",
                    activo ? "La cuenta fue activada." : "La cuenta fue desactivada.");
        } catch (ReglaNegocioException ex) {
            atributos.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
}
