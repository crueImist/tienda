package com.tienda;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    //Las claves en la tabla usuario deben estar encriptadas con BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/index", "/login", "/registro/**", "/consultas/**", "/carrito/**",
                        "/css/**", "/js/**", "/img/**", "/fav/**", "/videos/**", "/audios/**",
                        "/webjars/**", "/error").permitAll()
                .requestMatchers("/categoria/guardar", "/categoria/eliminar", "/categoria/modificar/**",
                        "/producto/guardar", "/producto/eliminar", "/producto/modificar/**").hasRole("ADMIN")
                .requestMatchers("/constante/**", "/usuario_rol/**").hasRole("ADMIN")
                .requestMatchers("/categoria/listado", "/producto/listado").hasAnyRole("ADMIN", "VENDEDOR")
                .anyRequest().authenticated())
                .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/").permitAll());
        return http.build();
    }
}
