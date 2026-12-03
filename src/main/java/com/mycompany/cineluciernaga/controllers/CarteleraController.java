/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.controllers;
import com.mycompany.cineluciernaga.domain.Funcion;
import com.mycompany.cineluciernaga.service.FuncionService;
import com.mycompany.cineluciernaga.service.PeliculaService;
import com.mycompany.cineluciernaga.service.ReglaNegocioException;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
/**
 *
 * @author brene
 */
@Controller
@RequiredArgsConstructor
public class CarteleraController {
    private final FuncionService funcionService;
    private final PeliculaService peliculaService;

    @GetMapping("/cartelera")
    public String mostrarCartelera(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) String genero,
            @RequestParam(required = false) String titulo,
            Model modelo) {

        List<Funcion> funciones = List.of();
        try {
            funciones = funcionService.buscarCartelera(desde, hasta, genero, titulo);
        } catch (ReglaNegocioException ex) {
            modelo.addAttribute("mensajeError", ex.getMessage());
        }

        modelo.addAttribute("funciones", funciones);
        modelo.addAttribute("disponibles", funcionService.calcularDisponibles(funciones));
        modelo.addAttribute("generos", peliculaService.listarGenerosActivos());
        modelo.addAttribute("desde", desde);
        modelo.addAttribute("hasta", hasta);
        modelo.addAttribute("genero", genero);
        modelo.addAttribute("titulo", titulo);
        return "cartelera";
    }
}
