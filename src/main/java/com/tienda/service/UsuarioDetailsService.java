package com.tienda.service;

import com.tienda.domain.Usuario;
import com.tienda.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("userDetailsService")
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final HttpSession session;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository, HttpSession session) {
        this.usuarioRepository = usuarioRepository;
        this.session = session;
    }

    //Este método busca el registro con el username pasado (del login), en la tabla usuario
    //Si lo encuentra guarda la foto del usuario en la sesión y genera los roles del usuario
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        //Se busca el usuario activo con ese username
        Usuario usuario = usuarioRepository.findByUsernameAndActivoTrue(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        //Si estamos acá... se encontró el usuario, guardamos la foto en la sesión
        session.setAttribute("imagenUsuario", usuario.getRutaImagen());

        //Se cargan los roles del usuario y se convierten en roles de seguridad (ROLE_xxx)
        Set<GrantedAuthority> roles = usuario.getRoles().stream()
                .map(rol -> rol.getRol().startsWith("ROLE_") ? rol.getRol() : "ROLE_" + rol.getRol())
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());

        //Se retorna el usuario con su información
        return User.withUsername(usuario.getUsername())
                .password(usuario.getPassword())
                .authorities(roles)
                .build();
    }
}
