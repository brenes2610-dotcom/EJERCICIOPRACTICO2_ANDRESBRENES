/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.service;
import com.mycompany.cineluciernaga.domain.Funcion;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
/**
 *
 * @author brene
 */
public interface FuncionService {
    
    List<Funcion> listar();

    Funcion obtener(Long id);

    Funcion guardar(Funcion datos);

    void cambiarEstado(Long id, boolean activa);

    List<Funcion> buscarCartelera(LocalDate desde, LocalDate hasta, String genero, String titulo);

    Map<Long, Integer> calcularDisponibles(List<Funcion> funciones);
}
