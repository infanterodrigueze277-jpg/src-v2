package com.biblioteca.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.servlet.util.matcher.MvcRequestMatcher;
import org.springframework.web.servlet.handler.HandlerMappingIntrospector;

import com.biblioteca.app.repositorio.UsuarioRepositorio;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

        @Bean
        public UserDetailsService userDetailsService(UsuarioRepositorio repo) {
                return username -> repo.findByUsername(username)
                                .map(u -> new org.springframework.security.core.userdetails.User(
                                                u.getUsername(),
                                                u.getPassword(),
                                                u.isEnabled(),
                                                true, true, true,
                                                u.getRoles().stream()
                                                                .map(r -> new SimpleGrantedAuthority(r.getNombre()))
                                                                .toList()))
                                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http, HandlerMappingIntrospector introspector)
                        throws Exception {
                MvcRequestMatcher.Builder mvc = new MvcRequestMatcher.Builder(introspector);

                http
                                .csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers(mvc.pattern("/"), mvc.pattern("/css/**"),
                                                                mvc.pattern("/js/**"),
                                                                mvc.pattern("/images/**"), mvc.pattern("/login"),
                                                                mvc.pattern("/registrar"), mvc.pattern("/error"),
                                                                mvc.pattern("/libro/**"),
                                                                mvc.pattern("/buscar"),
                                                                mvc.pattern("/forgot-password"),
                                                                mvc.pattern("/reset-password"),
                                                                mvc.pattern("/verify-code"))
                                                .permitAll()
                                                .requestMatchers(mvc.pattern("/admin/**"))
                                                .hasAnyAuthority("ROLE_ADMIN", "ROLE_BIBLIOTECARIO")
                                                .requestMatchers(mvc.pattern("/prestamos/**"))
                                                .hasAnyAuthority("ROLE_USUARIO", "ROLE_ADMIN", "ROLE_BIBLIOTECARIO")
                                                .requestMatchers(mvc.pattern("/usuario/**"))
                                                .hasAuthority("ROLE_USUARIO")
                                                .anyRequest().authenticated())
                                .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
                                .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout"))
                                .httpBasic(Customizer.withDefaults());

                return http.build();
        }
}
