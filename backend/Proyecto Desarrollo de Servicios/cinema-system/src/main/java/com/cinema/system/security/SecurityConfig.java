package com.cinema.system.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.config.Customizer;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    // BCrypt para cifrar passwords
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Proveedor de autenticacion
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // Gestor de autenticacion
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // Configuracion de seguridad
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {
        http
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
            	    // Rutas publicas sin token
            	    .requestMatchers("/api/auth/**").permitAll()
            	    .requestMatchers("/api/movies/**").permitAll()
            	    .requestMatchers("/api/showings/**").permitAll()
            	    .requestMatchers("/api/snacks/active").permitAll()
            	    .requestMatchers("/api/snacks/category/**").permitAll()

            	    // Rutas del cliente
            	    .requestMatchers("/api/tickets/**").hasAnyRole(
            	        "ADMIN", "CASHIER", "CLIENT")
            	    .requestMatchers("/api/snack-orders/**").hasAnyRole(
            	        "ADMIN", "CASHIER", "CLIENT")
            	    .requestMatchers("/api/sales").hasAnyRole(
            	        "ADMIN", "CASHIER", "CLIENT")
            	    .requestMatchers("/api/sales/user/**").hasAnyRole(
            	        "ADMIN", "CASHIER", "CLIENT")
            	    .requestMatchers("/api/users/by-username/**").authenticated()
            	    .requestMatchers("/api/users/**").hasRole("ADMIN")

            	    .requestMatchers("/api/sales/client/**").hasAnyRole(
            	    	    "ADMIN", "CASHIER", "CLIENT")
            	    	.requestMatchers("/api/sales/**").hasAnyRole("ADMIN", "CASHIER")
            	    
            	    // Rutas solo admin y cajero
            	    .requestMatchers("/api/sales/**").hasAnyRole("ADMIN", "CASHIER")
            	    .requestMatchers("/api/users/**").hasRole("ADMIN")
            	    .requestMatchers("/api/snacks/**").hasAnyRole("ADMIN", "CASHIER")
            	    .requestMatchers("/api/access/**").hasAnyRole("ADMIN", "DOORMAN")

            	    .anyRequest().authenticated())
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}