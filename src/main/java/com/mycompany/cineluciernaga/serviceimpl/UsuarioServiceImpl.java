/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.serviceimpl;
import com.mycompany.cineluciernaga.domain.Rol;
import com.mycompany.cineluciernaga.domain.Usuario;
import com.mycompany.cineluciernaga.repository.RolRepository;
import com.mycompany.cineluciernaga.repository.UsuarioRepository;
import com.mycompany.cineluciernaga.service.ReglaNegocioException;
import com.mycompany.cineluciernaga.service.UsuarioService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author brene
 */

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService{
    private static final String ROL_PUBLICO = "USUARIO";
    private static final int LONGITUD_MINIMA_CLAVE = 8;

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAllByOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario obtener(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("El usuario solicitado no existe"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rol> listarRoles() {
        return rolRepository.findAll();
    }

    @Override
    @Transactional
    public Usuario registrarPublico(String nombre, String email, String clave) {
        // El registro público siempre asigna el rol USUARIO, sin importar lo que llegue del formulario.
        Rol rol = rolRepository.findByNombre(ROL_PUBLICO)
                .orElseThrow(() -> new ReglaNegocioException("No existe el rol USUARIO en la base de datos"));
        return guardarNuevo(nombre, email, clave, rol);
    }

    @Override
    @Transactional
    public Usuario crear(Usuario datos, String clave, Long rolId) {
        return guardarNuevo(datos.getNombre(), datos.getEmail(), clave, buscarRol(rolId));
    }

    @Override
    @Transactional
    public Usuario actualizar(Long id, Usuario datos, String claveNueva, Long rolId) {
        Usuario destino = obtener(id);
        validarNombre(datos.getNombre());
        String correo = normalizarCorreo(datos.getEmail());
        if (usuarioRepository.existsByEmailAndIdNot(correo, id)) {
            throw new ReglaNegocioException("Ya existe una cuenta con ese correo");
        }

        destino.setNombre(datos.getNombre().trim());
        destino.setEmail(correo);
        destino.setRol(buscarRol(rolId));
        if (claveNueva != null && !claveNueva.isBlank()) {
            validarClave(claveNueva);
            destino.setPassword(passwordEncoder.encode(claveNueva));
        }
        return usuarioRepository.save(destino);
    }

    @Override
    @Transactional
    public void cambiarEstado(Long id, boolean activo, String emailSolicitante) {
        Usuario usuario = obtener(id);
        if (!activo && usuario.getEmail().equalsIgnoreCase(emailSolicitante)) {
            throw new ReglaNegocioException("No puede desactivar su propia cuenta");
        }
        usuario.setActivo(activo);
        usuarioRepository.save(usuario);
    }

    private Usuario guardarNuevo(String nombre, String email, String clave, Rol rol) {
        validarNombre(nombre);
        String correo = normalizarCorreo(email);
        validarClave(clave);
        if (usuarioRepository.existsByEmail(correo)) {
            throw new ReglaNegocioException("Ya existe una cuenta con ese correo");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre.trim());
        usuario.setEmail(correo);
        usuario.setPassword(passwordEncoder.encode(clave));
        usuario.setRol(rol);
        usuario.setActivo(true);
        return usuarioRepository.save(usuario);
    }

    private Rol buscarRol(Long rolId) {
        if (rolId == null) {
            throw new ReglaNegocioException("Seleccione un rol");
        }
        return rolRepository.findById(rolId)
                .orElseThrow(() -> new ReglaNegocioException("El rol seleccionado no existe"));
    }

    private void validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ReglaNegocioException("El nombre es obligatorio");
        }
    }

    private String normalizarCorreo(String email) {
        if (email == null || email.isBlank()) {
            throw new ReglaNegocioException("El correo es obligatorio");
        }
        return email.trim().toLowerCase();
    }

    private void validarClave(String clave) {
        if (clave == null || clave.length() < LONGITUD_MINIMA_CLAVE) {
            throw new ReglaNegocioException(
                    "La contraseña debe tener al menos " + LONGITUD_MINIMA_CLAVE + " caracteres");
        }
    }
}
