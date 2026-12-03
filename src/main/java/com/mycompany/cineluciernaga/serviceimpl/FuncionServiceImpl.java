/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.serviceimpl;
import com.mycompany.cineluciernaga.domain.Funcion;
import com.mycompany.cineluciernaga.domain.Pelicula;
import com.mycompany.cineluciernaga.repository.FuncionRepository;
import com.mycompany.cineluciernaga.repository.PeliculaRepository;
import com.mycompany.cineluciernaga.repository.ReservaRepository;
import com.mycompany.cineluciernaga.service.FuncionService;
import com.mycompany.cineluciernaga.service.FuncionService;
import com.mycompany.cineluciernaga.service.ReglaNegocioException;
import com.mycompany.cineluciernaga.service.ReglaNegocioException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/**
 *
 * @author brene
 */
@Service
@RequiredArgsConstructor
public class FuncionServiceImpl implements FuncionService{
    private final FuncionRepository funcionRepository;
    private final PeliculaRepository peliculaRepository;
    private final ReservaRepository reservaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> listar() {
        return funcionRepository.findAllByOrderByFechaHoraDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Funcion obtener(Long id) {
        return funcionRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("La función solicitada no existe"));
    }

    @Override
    @Transactional
    public Funcion guardar(Funcion datos) {
        if (datos.getPelicula() == null || datos.getPelicula().getId() == null) {
            throw new ReglaNegocioException("Seleccione una película");
        }
        if (datos.getSala() == null || datos.getSala().isBlank()) {
            throw new ReglaNegocioException("La sala es obligatoria");
        }
        if (datos.getFechaHora() == null) {
            throw new ReglaNegocioException("La fecha y hora son obligatorias");
        }
        if (datos.getPrecio() == null || datos.getPrecio().signum() < 0) {
            throw new ReglaNegocioException("El precio no puede ser negativo");
        }
        if (datos.getCapacidad() == null || datos.getCapacidad() <= 0) {
            throw new ReglaNegocioException("La capacidad debe ser mayor que cero");
        }

        Pelicula pelicula = peliculaRepository.findById(datos.getPelicula().getId())
                .orElseThrow(() -> new ReglaNegocioException("La película seleccionada no existe"));
        if (!pelicula.isActiva()) {
            throw new ReglaNegocioException("La película seleccionada está desactivada");
        }

        String sala = datos.getSala().trim();
        Funcion destino;

        if (datos.getId() == null) {
            validarFechaFutura(datos.getFechaHora());
            if (funcionRepository.existsBySalaAndFechaHora(sala, datos.getFechaHora())) {
                throw new ReglaNegocioException("Ya existe una función en esa sala a esa hora");
            }
            destino = new Funcion();
        } else {
            // Se bloquea la fila para que no choque con una reserva que se esté haciendo en ese momento.
            destino = funcionRepository.buscarConBloqueo(datos.getId())
                    .orElseThrow(() -> new ReglaNegocioException("La función solicitada no existe"));
            if (!destino.getFechaHora().equals(datos.getFechaHora())) {
                validarFechaFutura(datos.getFechaHora());
            }
            if (funcionRepository.existsBySalaAndFechaHoraAndIdNot(sala, datos.getFechaHora(), destino.getId())) {
                throw new ReglaNegocioException("Ya existe una función en esa sala a esa hora");
            }
            long confirmadas = entradasConfirmadas(destino.getId());
            if (datos.getCapacidad() < confirmadas) {
                throw new ReglaNegocioException(
                        "La capacidad no puede ser menor que las entradas ya reservadas (" + confirmadas + ")");
            }
        }

        destino.setPelicula(pelicula);
        destino.setSala(sala);
        destino.setFechaHora(datos.getFechaHora());
        destino.setPrecio(datos.getPrecio());
        destino.setCapacidad(datos.getCapacidad());
        return funcionRepository.save(destino);
    }

    @Override
    @Transactional
    public void cambiarEstado(Long id, boolean activa) {
        Funcion funcion = obtener(id);
        funcion.setActiva(activa);
        funcionRepository.save(funcion);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> buscarCartelera(LocalDate desde, LocalDate hasta, String genero, String titulo) {
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            throw new ReglaNegocioException("La fecha final no puede ser anterior a la inicial");
        }
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime inicio = (desde == null) ? ahora : desde.atStartOfDay();
        LocalDateTime fin = (hasta == null) ? ahora.plusYears(50) : hasta.atTime(23, 59, 59);
        String generoLimpio = (genero == null) ? "" : genero.trim();
        String tituloLimpio = (titulo == null) ? "" : titulo.trim();
        return funcionRepository.buscarCartelera(ahora, inicio, fin, generoLimpio, tituloLimpio);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Integer> calcularDisponibles(List<Funcion> funciones) {
        Map<Long, Integer> disponibles = new HashMap<>();
        for (Funcion funcion : funciones) {
            long libres = funcion.getCapacidad() - entradasConfirmadas(funcion.getId());
            disponibles.put(funcion.getId(), (int) Math.max(0, libres));
        }
        return disponibles;
    }

    private long entradasConfirmadas(Long funcionId) {
        Long total = reservaRepository.sumarEntradasConfirmadas(funcionId);
        return (total == null) ? 0 : total;
    }

    private void validarFechaFutura(LocalDateTime fechaHora) {
        if (!fechaHora.isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("La función debe programarse en una fecha y hora futuras");
        }
    }
}
