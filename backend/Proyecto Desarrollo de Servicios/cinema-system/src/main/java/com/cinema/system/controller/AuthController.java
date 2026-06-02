package com.cinema.system.controller;

import com.cinema.system.dto.LoginRequestDTO;
import com.cinema.system.dto.LoginResponseDTO;
import com.cinema.system.dto.RegisterRequestDTO;
import com.cinema.system.dto.UserDTO;
import com.cinema.system.service.UserService;
import com.cinema.system.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    // POST - Login
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @RequestBody LoginRequestDTO request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()));

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        String role = userDetails.getAuthorities()
                .iterator().next().getAuthority();

        String token = jwtUtil.generateToken(
                userDetails.getUsername(), role);

        return ResponseEntity.ok(new LoginResponseDTO(
                token,
                userDetails.getUsername(),
                role,
                "Login exitoso"));
    }

    // POST - Registro
    @PostMapping("/register")
    public ResponseEntity<UserDTO> register(
            @RequestBody RegisterRequestDTO request) {
        UserDTO user = userService.register(request);
        return ResponseEntity.ok(user);
    }
}