/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.serviceimpl;
import com.mycompany.cineluciernaga.domain.Pelicula;
import com.mycompany.cineluciernaga.repository.PeliculaRepository;
import com.mycompany.cineluciernaga.service.PeliculaService;
import com.mycompany.cineluciernaga.service.PeliculaService;
import com.mycompany.cineluciernaga.service.ReglaNegocioException;
import com.mycompany.cineluciernaga.service.ReglaNegocioException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/**
 *
 * @author brene
 */
@Service
@RequiredArgsConstructor
public class PeliculaServiceImpl implements PeliculaService{
    private final PeliculaRepository peliculaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> listar() {
        return peliculaRepository.findAllByOrderByTituloAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> listarActivas() {
        return peliculaRepository.findByActivaTrueOrderByTituloAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> listarGenerosActivos() {
        return peliculaRepository.listarGenerosActivos();
    }

    @Override
    @Transactional(readOnly = true)
    public Pelicula obtener(Long id) {
        return peliculaRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("La película solicitada no existe"));
    }

    @Override
    @Transactional
    public Pelicula guardar(Pelicula datos) {
        if (datos.getTitulo() == null || datos.getTitulo().isBlank()) {
            throw new ReglaNegocioException("El título es obligatorio");
        }
        if (datos.getGenero() == null || datos.getGenero().isBlank()) {
            throw new ReglaNegocioException("El género es obligatorio");
        }
        if (datos.getDuracionMin() == null || datos.getDuracionMin() <= 0) {
            throw new ReglaNegocioException("La duración debe ser mayor que cero");
        }
        if (datos.getSinopsis() == null || datos.getSinopsis().isBlank()) {
            throw new ReglaNegocioException("La sinopsis es obligatoria");
        }

        Pelicula destino = (datos.getId() == null) ? new Pelicula() : obtener(datos.getId());
        destino.setTitulo(datos.getTitulo().trim());
        destino.setGenero(datos.getGenero().trim());
        destino.setDuracionMin(datos.getDuracionMin());
        destino.setSinopsis(datos.getSinopsis().trim());
        return peliculaRepository.save(destino);
    }

    @Override
    @Transactional
    public void cambiarEstado(Long id, boolean activa) {
        Pelicula pelicula = obtener(id);
        pelicula.setActiva(activa);
        peliculaRepository.save(pelicula);
    }
}
