/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.cineluciernaga.repository;
import com.mycompany.cineluciernaga.domain.Reserva;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
/**
 *
 * @author brene
 */
@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long>{
    List<Reserva> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);

    // Devuelve la reserva solo si pertenece a ese usuario (verificación de titularidad).
    Optional<Reserva> findByIdAndUsuarioId(Long id, Long usuarioId);

    boolean existsByFuncionId(Long funcionId);

    @Query("""
            SELECT COALESCE(SUM(r.cantidad), 0L) FROM Reserva r
            WHERE r.funcion.id = :funcionId AND r.estado = 'CONFIRMADA'
            """)
    Long sumarEntradasConfirmadas(@Param("funcionId") Long funcionId);
}
