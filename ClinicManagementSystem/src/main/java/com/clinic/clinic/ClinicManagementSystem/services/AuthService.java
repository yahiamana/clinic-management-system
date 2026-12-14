package com.clinic.clinic.ClinicManagementSystem.services;


import com.clinic.clinic.ClinicManagementSystem.dtos.auth.AuthResponse;
import com.clinic.clinic.ClinicManagementSystem.dtos.auth.LoginRequest;
import com.clinic.clinic.ClinicManagementSystem.dtos.auth.RegisterRequest;
import com.clinic.clinic.ClinicManagementSystem.jwt.JwtService;
import com.clinic.clinic.ClinicManagementSystem.models.Patient;
import com.clinic.clinic.ClinicManagementSystem.models.User;
import com.clinic.clinic.ClinicManagementSystem.models.enums.Role;
import com.clinic.clinic.ClinicManagementSystem.repositories.PatientRepo;
import com.clinic.clinic.ClinicManagementSystem.repositories.UserRepo;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PatientRepo patientRepo;

    public AuthService(UserRepo userRepo,PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                       JwtService jwtService,PatientRepo patientRepo){
        this.authenticationManager=authenticationManager;
        this.jwtService=jwtService;
        this.passwordEncoder=passwordEncoder;
        this.userRepo=userRepo;
        this.patientRepo=patientRepo;
    }

    public AuthResponse signUp(RegisterRequest request){
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (!request.password().equals(request.confirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }
        if (userRepo.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        }
        if (userRepo.existsByPhone(request.phone())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone already in use");
        }
        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setPhone(request.phone());
        user.setRole(Role.PATIENT);
        User savedUser = userRepo.save(user);

        // Create Patient profile
        Patient patient = new Patient();
        patient.setUser(savedUser);

        patientRepo.save(patient);
        return new AuthResponse(jwtService.generateToken(savedUser));

    }
    public AuthResponse login(LoginRequest request){
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.password()
                )
        );

        User user = userRepo.findByEmail(email)
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid credentials")
                );

        return new AuthResponse(jwtService.generateToken(user));
    }

}
