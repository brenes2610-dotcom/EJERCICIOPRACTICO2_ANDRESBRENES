/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.controllers;
import com.mycompany.cineluciernaga.dto.ContactoForm;
import jakarta.validation.Valid;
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
public class InicioController {
    @GetMapping({"/", "/index"})
    public String mostrarInicio() {
        return "index";
    }

    @GetMapping("/contacto")
    public String mostrarContacto(Model modelo) {
        if (!modelo.containsAttribute("contactoForm")) {
            modelo.addAttribute("contactoForm", new ContactoForm());
        }
        return "contacto";
    }

    @PostMapping("/contacto")
    public String enviarContacto(@Valid @ModelAttribute("contactoForm") ContactoForm formulario,
                                 BindingResult resultado,
                                 RedirectAttributes atributos) {
        if (resultado.hasErrors()) {
            return "contacto";
        }
        // Se redirige (patrón Post/Redirect/Get) y se lleva el formulario para confirmarlo en pantalla.
        atributos.addFlashAttribute("confirmacion", formulario);
        return "redirect:/contacto";
    } 
}
