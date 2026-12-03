/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.cineluciernaga.repository;
import com.mycompany.cineluciernaga.domain.Funcion;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
/**
 *
 * @author brene
 */
@Repository
public interface FuncionRepository extends JpaRepository<Funcion, Long>{
    List<Funcion> findAllByOrderByFechaHoraDesc();
        boolean existsBySalaAndFechaHora(String sala, LocalDateTime fechaHora);

        boolean existsBySalaAndFechaHoraAndIdNot(String sala, LocalDateTime fechaHora, Long id);

    // Cartelera pública: funciones futuras y activas de películas activas, con filtros.
    @Query("""
            SELECT f FROM Funcion f
            JOIN FETCH f.pelicula p
            WHERE f.activa = true
              AND p.activa = true
              AND f.fechaHora > :ahora
              AND f.fechaHora BETWEEN :desde AND :hasta
              AND (:genero = '' OR LOWER(p.genero) = LOWER(:genero))
              AND (:titulo = '' OR LOWER(p.titulo) LIKE LOWER(CONCAT('%', :titulo, '%')))
            ORDER BY f.fechaHora ASC
            """)
    List<Funcion> buscarCartelera(@Param("ahora") LocalDateTime ahora,
                                  @Param("desde") LocalDateTime desde,
                                  @Param("hasta") LocalDateTime hasta,
                                  @Param("genero") String genero,
                                  @Param("titulo") String titulo);

    // Bloquea la fila de la función mientras dura la transacción: así dos reservas
    // simultáneas no pueden pasarse de la capacidad.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Funcion f WHERE f.id = :id")
    Optional<Funcion> buscarConBloqueo(@Param("id") Long id); 
}
