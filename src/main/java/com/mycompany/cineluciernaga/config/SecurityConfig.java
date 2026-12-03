/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cineluciernaga.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
/**
 *
 * @author brene
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
      private static final String[] URLS_PUBLICAS = {
        "/", "/index", "/cartelera", "/contacto", "/registro/**",
        "/login", "/acceso_denegado", "/error",
        "/css/**", "/js/**", "/img/**", "/webjars/**"
    };

    private static final String[] URLS_USUARIO = {"/reservas/**"};

    private static final String[] URLS_ADMIN = {"/admin/**"};

    @Bean
    public PasswordEncoder codificadorClaves() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationSuccessHandler redireccionPorRol() {
        return (request, response, autenticacion) -> {
            boolean esAdmin = autenticacion.getAuthorities().stream()
                    .anyMatch(permiso -> permiso.getAuthority().equals("ROLE_ADMIN"));
            response.sendRedirect(request.getContextPath() + (esAdmin ? "/admin" : "/cartelera"));
        };
    }

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http,
            AuthenticationSuccessHandler redireccionPorRol) throws Exception {
        http
                .authorizeHttpRequests(reglas -> reglas
                        .requestMatchers(URLS_PUBLICAS).permitAll()
                        .requestMatchers(URLS_USUARIO).hasRole("USUARIO")
                        .requestMatchers(URLS_ADMIN).hasRole("ADMIN")
                        .anyRequest().authenticated())
               .formLogin(formulario -> formulario
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler(redireccionPorRol)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(salida -> salida
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .deleteCookies("JSESSIONID")
                        .permitAll())
                .exceptionHandling(errores -> errores
                        .accessDeniedPage("/acceso_denegado"));
        return http.build();
    }
}
