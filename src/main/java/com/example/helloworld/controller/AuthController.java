package com.example.helloworld.controller;

import com.example.helloworld.dto.JwtResponseDTO;
import com.example.helloworld.dto.LoginRequestDTO;
import com.example.helloworld.security.JwtUtils;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    //
    //
    // [MODIFICA 1]
    // Definizione degli utenti cablati per sviluppo (username -> password).
    // In Java 21, Map.of crea una mappa immutabile ottimizzata.
    //
    private static final Map<String, String> HARDCODED_USERS = Map.of(
            "admin", "password0",
            "user1", "password1",
            "user2", "password2"
    );



    // 1. API di Login: Autentica su LDAP e ritorna Access Token + Refresh Cookie
    @PostMapping("/login")
    public ResponseEntity<JwtResponseDTO> authenticateUser(@RequestBody LoginRequestDTO loginRequest, HttpServletResponse response) {

        // Questo invoca il Provider LDAP configurato in SecurityConfig
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.username(), loginRequest.password()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // Genera Access Token
        String jwt = jwtUtils.generateJwtToken(authentication);

        // Genera Refresh Token
        String refreshToken = jwtUtils.generateRefreshTokenFromUsername(userDetails.getUsername());

        // Salva Refresh Token in HttpOnly Cookie
        ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(false) // Imposta a true se usi HTTPS
                .path("/auth/refresh") // Il cookie viene inviato solo a questo endpoint
                .maxAge(24 * 60 * 60) // 1 giorno
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());

        String roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        return ResponseEntity.ok(new JwtResponseDTO(
                jwt,
                "Bearer",
                userDetails.getUsername(),
                roles
        ));
    }

    // 2. API di Refresh: Legge il cookie e genera un nuovo Access Token
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(HttpServletRequest request) {
        // Estrai il cookie
        String refreshToken = Arrays.stream(request.getCookies() != null ? request.getCookies() : new Cookie[]{})
                .filter(cookie -> "refresh_token".equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);

        if (refreshToken != null && jwtUtils.validateJwtToken(refreshToken)) {
            String username = jwtUtils.getUserNameFromJwtToken(refreshToken);

            // In uno scenario senza DB, rigeneriamo l'access token basandoci sullo username
            // Nota: qui perdiamo i ruoli aggiornati se non rifacciamo la query LDAP.
            // Se servono i ruoli nell'access token, dovresti o metterli anche nel refresh token
            // o (meglio) ricaricare l'utente da LDAP qui (usando UserDetailsService).

            // Simuliamo ricaricamento o creazione token semplificato:
            // (Per produzione reale: iniettare UserDetailsService e fare loadUserByUsername(username))

            // Mock Authentication per generare il token
            // ATTENZIONE: Qui dovresti idealmente richiamare LDAP per riprendere i ruoli aggiornati
            // UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // Esempio semplificato che crea token valido
            String newAccessToken = io.jsonwebtoken.Jwts.builder()
                    .setSubject(username)
                    .setIssuedAt(new java.util.Date())
                    .setExpiration(new java.util.Date((new java.util.Date()).getTime() + 900000)) // 15 min
                    .signWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(io.jsonwebtoken.io.Decoders.BASE64.decode("ChiaveSuperSegretaPerFirmareITokenJWTDiSpringbootCheDeveEssereMoltoLunga12345!")))
                    .compact();

            return ResponseEntity.ok(new JwtResponseDTO(newAccessToken, "Bearer", username, "REFRESHED_ROLE_CHECK_LDAP"));
        }

        return ResponseEntity.status(403).body("Refresh token is invalid or expired!");
    }


    //
    //
    // [MODIFICA 2]
    // Nuovo endpoint per login "plain" senza LDAP.
    // Verifica le credenziali su lista statica e genera JWT validi.
    //
    @PostMapping("/login/plain")
    public ResponseEntity<?> authenticateUserPlain(@RequestBody LoginRequestDTO loginRequest, HttpServletResponse response) {
        String username = loginRequest.username();
        String password = loginRequest.password();

        //
        //
        // Verifica manuale delle credenziali
        //
        if (!HARDCODED_USERS.containsKey(username) || !HARDCODED_USERS.get(username).equals(password)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenziali non valide (Mock Login)");
        }

        //
        //
        // Definizione dei ruoli in base all'utente
        //
        List<SimpleGrantedAuthority> authorities;
        if ("admin".equals(username)) {
            authorities = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"), new SimpleGrantedAuthority("ROLE_USER"));
        } else {
            authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
        }

        //
        //
        // Creazione manuale dell'oggetto UserDetails e Authentication.
        // Necessario perché JwtUtils si aspetta un Principal di tipo UserDetails.
        //
        UserDetails userDetails = new User(username, password, authorities);

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                authorities
        );

        //
        //
        // Impostiamo il contesto di sicurezza (opzionale per questa richiesta, ma utile)
        //
        SecurityContextHolder.getContext().setAuthentication(authentication);

        //
        //
        // Generazione Token (riutilizziamo la stessa logica di JwtUtils)
        //
        String jwt = jwtUtils.generateJwtToken(authentication);
        String refreshToken = jwtUtils.generateRefreshTokenFromUsername(username);

        //
        //
        // Impostazione Cookie Refresh
        //
        ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(false)
                .path("/auth/refresh")
                .maxAge(24 * 60 * 60)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());

        //
        //
        // Costruzione risposta
        //
        String roles = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        return ResponseEntity.ok(new JwtResponseDTO(
                jwt,
                "Bearer",
                username,
                roles
        ));
    }

}





















