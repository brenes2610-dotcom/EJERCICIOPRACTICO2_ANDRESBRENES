/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.service;
import com.mycompany.cineluciernaga.domain.Pelicula;
import java.util.List;

/**
 *
 * @author brene
 */
public interface PeliculaService {
    List<Pelicula> listar();

    List<Pelicula> listarActivas();

    List<String> listarGenerosActivos();

    Pelicula obtener(Long id);

    Pelicula guardar(Pelicula datos);

    void cambiarEstado(Long id, boolean activa);
}
