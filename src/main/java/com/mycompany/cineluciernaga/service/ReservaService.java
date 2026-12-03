/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.cineluciernaga.service;
import com.mycompany.cineluciernaga.domain.Reserva;
import java.util.List;
/**
 *
 * @author brene
 */
public interface ReservaService {
    Reserva reservar(Long funcionId, Integer cantidad, String emailUsuario);

    List<Reserva> listarPorUsuario(String emailUsuario);

    Reserva obtenerPropia(Long reservaId, String emailUsuario);

    void cancelar(Long reservaId, String emailUsuario);
}
