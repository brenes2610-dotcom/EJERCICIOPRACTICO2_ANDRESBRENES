/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.controllers;
import com.mycompany.cineluciernaga.domain.Funcion;
import com.mycompany.cineluciernaga.domain.Pelicula;
import com.mycompany.cineluciernaga.service.FuncionService;
import com.mycompany.cineluciernaga.service.PeliculaService;
import com.mycompany.cineluciernaga.service.ReglaNegocioException;
import jakarta.validation.Valid;
import java.util.List;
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
@RequestMapping("/admin/funciones")
@RequiredArgsConstructor
public class AdminFuncionController {
    private final FuncionService funcionService;
    private final PeliculaService peliculaService;

    // Películas que se pueden elegir en el formulario.
    @ModelAttribute("peliculas")
    public List<Pelicula> cargarPeliculasActivas() {
        return peliculaService.listarActivas();
    }

    @GetMapping
    public String listar(Model modelo) {
        List<Funcion> funciones = funcionService.listar();
        modelo.addAttribute("funciones", funciones);
        modelo.addAttribute("disponibles", funcionService.calcularDisponibles(funciones));
        return "admin/funciones/lista";
    }

    @GetMapping("/nueva")
    public String mostrarFormularioNuevo(Model modelo) {
        Funcion funcion = new Funcion();
        funcion.setPelicula(new Pelicula());
        modelo.addAttribute("funcion", funcion);
        return "admin/funciones/formulario";
    }

    @GetMapping("/{id}")
    public String consultar(@PathVariable Long id, Model modelo, RedirectAttributes atributos) {
        try {
            Funcion funcion = funcionService.obtener(id);
            modelo.addAttribute("funcion", funcion);
            modelo.addAttribute("disponibles", funcionService.calcularDisponibles(List.of(funcion)).get(id));
            return "admin/funciones/detalle";
        } catch (ReglaNegocioException ex) {
            atributos.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/admin/funciones";
        }
    }

    @GetMapping("/{id}/editar")
    public String mostrarFormularioEdicion(@PathVariable Long id, Model modelo, RedirectAttributes atributos) {
        try {
            modelo.addAttribute("funcion", funcionService.obtener(id));
            return "admin/funciones/formulario";
        } catch (ReglaNegocioException ex) {
            atributos.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/admin/funciones";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("funcion") Funcion funcion,
                          BindingResult resultado,
                          Model modelo,
                          RedirectAttributes atributos) {
        if (resultado.hasErrors()) {
            return "admin/funciones/formulario";
        }
        try {
            funcionService.guardar(funcion);
        } catch (ReglaNegocioException ex) {
            modelo.addAttribute("mensajeError", ex.getMessage());
            return "admin/funciones/formulario";
        }
        atributos.addFlashAttribute("mensajeExito", "La función se guardó correctamente.");
        return "redirect:/admin/funciones";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id,
                                @RequestParam boolean activa,
                                RedirectAttributes atributos) {
        try {
            funcionService.cambiarEstado(id, activa);
            atributos.addFlashAttribute("mensajeExito",
                    activa ? "La función fue activada." : "La función fue desactivada.");
        } catch (ReglaNegocioException ex) {
            atributos.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/funciones";
    }
}
