/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.serviceimpl;
import com.mycompany.cineluciernaga.domain.Funcion;
import com.mycompany.cineluciernaga.domain.Reserva;
import com.mycompany.cineluciernaga.domain.Usuario;
import com.mycompany.cineluciernaga.repository.FuncionRepository;
import com.mycompany.cineluciernaga.repository.ReservaRepository;
import com.mycompany.cineluciernaga.repository.UsuarioRepository;
import com.mycompany.cineluciernaga.service.ReglaNegocioException;
import com.mycompany.cineluciernaga.service.ReservaService;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
/**
 *
 * @author brene
 */
@Service
@RequiredArgsConstructor
public class ReservaServiceImpl implements ReservaService{
    private final ReservaRepository reservaRepository;
    private final FuncionRepository funcionRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Reserva reservar(Long funcionId, Integer cantidad, String emailUsuario) {
        if (cantidad == null || cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad de entradas debe ser mayor que cero");
        }

        // Lo primero es bloquear la fila de la función: las reservas simultáneas
        // de esa función se atienden una por una, así no se sobrepasa la capacidad.
        Funcion funcion = funcionRepository.buscarConBloqueo(funcionId)
                .orElseThrow(() -> new ReglaNegocioException("La función solicitada no existe"));

        Usuario usuario = buscarUsuarioActivo(emailUsuario);

        if (!funcion.isActiva() || !funcion.getPelicula().isActiva()) {
            throw new ReglaNegocioException("La función no está disponible");
        }
        if (!funcion.getFechaHora().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("La función ya comenzó, no se pueden reservar entradas");
        }

        long libres = Math.max(0, funcion.getCapacidad() - entradasConfirmadas(funcionId));
        if (libres == 0) {
            throw new ReglaNegocioException("La función está agotada");
        }
        if (cantidad > libres) {
            throw new ReglaNegocioException("Solo quedan " + libres + " entradas disponibles");
        }

        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setFuncion(funcion);
        reserva.setCantidad(cantidad);
        reserva.setEstado(Reserva.CONFIRMADA);
        return reservaRepository.save(reserva);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> listarPorUsuario(String emailUsuario) {
        Usuario usuario = buscarUsuarioActivo(emailUsuario);
        return reservaRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuario.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Reserva obtenerPropia(Long reservaId, String emailUsuario) {
        Usuario usuario = buscarUsuarioActivo(emailUsuario);
        return reservaRepository.findByIdAndUsuarioId(reservaId, usuario.getId())
                .orElseThrow(() -> new ReglaNegocioException("La reserva no existe o no le pertenece"));
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void cancelar(Long reservaId, String emailUsuario) {
        Usuario usuario = buscarUsuarioActivo(emailUsuario);
        Reserva reserva = reservaRepository.findByIdAndUsuarioId(reservaId, usuario.getId())
                .orElseThrow(() -> new ReglaNegocioException("La reserva no existe o no le pertenece"));

        if (Reserva.CANCELADA.equals(reserva.getEstado())) {
            throw new ReglaNegocioException("La reserva ya estaba cancelada");
        }
        if (!reserva.getFuncion().getFechaHora().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("No se puede cancelar una reserva de una función que ya comenzó");
        }

        // La reserva se conserva con estado CANCELADA. El cupo se libera solo,
        // porque los cupos ocupados se calculan sumando únicamente las CONFIRMADA.
        reserva.setEstado(Reserva.CANCELADA);
        reservaRepository.save(reserva);
    }

    private Usuario buscarUsuarioActivo(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ReglaNegocioException("El usuario no existe"));
        if (!usuario.isActivo()) {
            throw new ReglaNegocioException("La cuenta está desactivada");
        }
        return usuario;
    }

    private long entradasConfirmadas(Long funcionId) {
        Long total = reservaRepository.sumarEntradasConfirmadas(funcionId);
        return (total == null) ? 0 : total;
    }
}
