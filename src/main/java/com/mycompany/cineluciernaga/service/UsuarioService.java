/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.cineluciernaga.service;
import com.mycompany.cineluciernaga.domain.Rol;
import com.mycompany.cineluciernaga.domain.Usuario;
import java.util.List;
/**
 *
 * @author brene
 */
public interface UsuarioService {
    List<Usuario> listar();

    Usuario obtener(Long id);

    List<Rol> listarRoles();

    Usuario registrarPublico(String nombre, String email, String clave);

    Usuario crear(Usuario datos, String clave, Long rolId);

    Usuario actualizar(Long id, Usuario datos, String claveNueva, Long rolId);

    void cambiarEstado(Long id, boolean activo, String emailSolicitante);
}
