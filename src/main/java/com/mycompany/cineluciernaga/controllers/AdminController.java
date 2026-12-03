/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.controllers;

import com.mycompany.cineluciernaga.service.FuncionService;
import com.mycompany.cineluciernaga.service.PeliculaService;
import com.mycompany.cineluciernaga.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
/**
 *
 * @author brene
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final PeliculaService peliculaService;
    private final FuncionService funcionService;
    private final UsuarioService usuarioService;

    @GetMapping
    public String mostrarPanel(Model modelo) {
        modelo.addAttribute("totalPeliculas", peliculaService.listar().size());
        modelo.addAttribute("totalFunciones", funcionService.listar().size());
        modelo.addAttribute("totalUsuarios", usuarioService.listar().size());
        return "admin/panel";
    }
}
