package com.example.helloworld.config;

import com.example.helloworld.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.BeanInitializationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.ldap.DefaultSpringSecurityContextSource;
import org.springframework.ldap.core.support.BaseLdapPathContextSource;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Collections;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${spring.ldap.urls}")
    private String ldapUrl;
    @Value("${spring.ldap.base}")
    private String ldapBaseDn;
    @Value("${spring.ldap.username}")
    private String ldapBindDn;
    @Value("${spring.ldap.password}")
    private String ldapBindPassword;
    @Value("${ldap.user.search-base}")
    private String userSearchBase;
    @Value("${ldap.user.search-filter}")
    private String userSearchFilter;
    @Value("${ldap.group.search-base}")
    private String groupSearchBase;
    @Value("${ldap.group.search-filter}")
    private String groupSearchFilter;

    // Iniettiamo il nostro filtro custom
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        try {
            http
                    .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                    .csrf(AbstractHttpConfigurer::disable)
                    // Stateless: Niente sessione server-side (JSESSIONID)
                    .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .authorizeHttpRequests(auth -> auth
                            // Permettiamo login e refresh a tutti
                            .requestMatchers("/auth/**").permitAll()
                            // Tutto il resto richiede autenticazione
                            .anyRequest().authenticated()
                    );

            // Aggiungiamo il filtro JWT prima di quello standard per Username/Password
            http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

            return http.build();
        } catch (Exception e) {
            throw new BeanInitializationException("Security configuration failed", e);
        }
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Specifica le origini permesse (es. il frontend Angular/React)
        configuration.setAllowedOrigins(List.of("http://localhost:4200", "http://localhost:3000"));

        // Specifica i metodi HTTP permessi
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // Specifica gli header permessi
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With"));

        // Se il client deve inviare credenziali (cookie, auth headers), imposta a true
        configuration.setAllowCredentials(true);

        // Espone header specifici al client (opzionale, utile se il frontend deve leggere header custom)
        configuration.setExposedHeaders(List.of("Authorization"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // Applica a tutti gli endpoint
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder =
                http.getSharedObject(AuthenticationManagerBuilder.class);

        authenticationManagerBuilder
                .ldapAuthentication()
                .userSearchBase(userSearchBase)
                .userSearchFilter(userSearchFilter)
                .groupSearchBase(groupSearchBase)
                .groupSearchFilter(groupSearchFilter)
                .contextSource(contextSource());

        return authenticationManagerBuilder.build();
    }

    @Bean
    public BaseLdapPathContextSource contextSource() {
        DefaultSpringSecurityContextSource contextSource =
                new DefaultSpringSecurityContextSource(Collections.singletonList(ldapUrl), ldapBaseDn);
        contextSource.setUserDn(ldapBindDn);
        contextSource.setPassword(ldapBindPassword);
        contextSource.afterPropertiesSet();
        return contextSource;
    }
}