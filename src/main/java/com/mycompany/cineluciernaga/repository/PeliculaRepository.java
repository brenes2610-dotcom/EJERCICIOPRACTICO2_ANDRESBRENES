/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.cineluciernaga.repository;
import com.mycompany.cineluciernaga.domain.Pelicula;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
/**
 *
 * @author brene
 */
@Repository
public interface PeliculaRepository  extends JpaRepository<Pelicula, Long>{
    
    List<Pelicula> findAllByOrderByTituloAsc();

    List<Pelicula> findByActivaTrueOrderByTituloAsc();

    @Query("SELECT DISTINCT p.genero FROM Pelicula p WHERE p.activa = true ORDER BY p.genero")
    List<String> listarGenerosActivos();
}
