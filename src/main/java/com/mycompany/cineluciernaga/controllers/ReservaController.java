/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.controllers;

import com.mycompany.cineluciernaga.service.ReglaNegocioException;
import com.mycompany.cineluciernaga.service.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/reservas")
@RequiredArgsConstructor
public class ReservaController {
    private final ReservaService reservaService;

    @GetMapping
    public String listarMisReservas(Authentication autenticacion, Model modelo) {
        modelo.addAttribute("reservas", reservaService.listarPorUsuario(autenticacion.getName()));
        return "reservas/mis-reservas";
    }

    @PostMapping("/reservar")
    public String reservar(@RequestParam Long funcionId,
                           @RequestParam(required = false) Integer cantidad,
                           Authentication autenticacion,
                           RedirectAttributes atributos) {
        try {
            reservaService.reservar(funcionId, cantidad, autenticacion.getName());
            atributos.addFlashAttribute("mensajeExito", "Reserva confirmada. Puede verla en esta lista.");
            return "redirect:/reservas";
        } catch (ReglaNegocioException ex) {
            atributos.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/cartelera";
        }
    }

    @GetMapping("/{id}")
    public String verReserva(@PathVariable Long id,
                             Authentication autenticacion,
                             Model modelo,
                             RedirectAttributes atributos) {
        try {
            modelo.addAttribute("reserva", reservaService.obtenerPropia(id, autenticacion.getName()));
            return "reservas/detalle";
        } catch (ReglaNegocioException ex) {
            atributos.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/reservas";
        }
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id,
                           Authentication autenticacion,
                           RedirectAttributes atributos) {
        try {
            reservaService.cancelar(id, autenticacion.getName());
            atributos.addFlashAttribute("mensajeExito", "La reserva fue cancelada y se liberó el cupo.");
        } catch (ReglaNegocioException ex) {
            atributos.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/reservas";
    }
}
