/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.controllers;
import com.mycompany.cineluciernaga.domain.Pelicula;
import com.mycompany.cineluciernaga.service.PeliculaService;
import com.mycompany.cineluciernaga.service.ReglaNegocioException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/admin/peliculas")
@RequiredArgsConstructor
public class AdminPeliculaController {
    
    private final PeliculaService peliculaService;

    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("peliculas", peliculaService.listar());
        return "admin/peliculas/lista";
    }

    @GetMapping("/nueva")
    public String mostrarFormularioNuevo(Model modelo) {
        modelo.addAttribute("pelicula", new Pelicula());
        return "admin/peliculas/formulario";
    }

    @GetMapping("/{id}")
    public String consultar(@PathVariable Long id, Model modelo, RedirectAttributes atributos) {
        try {
            modelo.addAttribute("pelicula", peliculaService.obtener(id));
            return "admin/peliculas/detalle";
        } catch (ReglaNegocioException ex) {
            atributos.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/admin/peliculas";
        }
    }

    @GetMapping("/{id}/editar")
    public String mostrarFormularioEdicion(@PathVariable Long id, Model modelo, RedirectAttributes atributos) {
        try {
            modelo.addAttribute("pelicula", peliculaService.obtener(id));
            return "admin/peliculas/formulario";
        } catch (ReglaNegocioException ex) {
            atributos.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/admin/peliculas";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("pelicula") Pelicula pelicula,
                          BindingResult resultado,
                          Model modelo,
                          RedirectAttributes atributos) {
        if (resultado.hasErrors()) {
            return "admin/peliculas/formulario";
        }
        try {
            peliculaService.guardar(pelicula);
        } catch (ReglaNegocioException ex) {
            modelo.addAttribute("mensajeError", ex.getMessage());
            return "admin/peliculas/formulario";
        }
        atributos.addFlashAttribute("mensajeExito", "La película se guardó correctamente.");
        return "redirect:/admin/peliculas";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id,
                                @RequestParam boolean activa,
                                RedirectAttributes atributos) {
        try {
            peliculaService.cambiarEstado(id, activa);
            atributos.addFlashAttribute("mensajeExito",
                    activa ? "La película fue activada." : "La película fue desactivada.");
        } catch (ReglaNegocioException ex) {
            atributos.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/peliculas";
    }
}
