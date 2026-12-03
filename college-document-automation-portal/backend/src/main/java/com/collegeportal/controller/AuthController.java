package com.collegeportal.controller;

import com.collegeportal.dto.*;
import com.collegeportal.model.*;
import com.collegeportal.repository.UserRepository;
import com.collegeportal.security.JwtService;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthController(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
  this.users=users; this.encoder=encoder; this.jwt=jwt;
 }
 @PostMapping("/register")
 public ResponseEntity<?> register(@RequestBody RegisterRequest r) {
  if(r.name()==null || r.name().isBlank() || r.email()==null || r.password()==null || r.password().length()<8)
   return ResponseEntity.badRequest().body(Map.of("message","Name, email and password (minimum 8 characters) are required."));
  if(users.existsByEmail(r.email().toLowerCase()))
   return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","Email is already registered."));
  User u=new User(); u.setName(r.name().trim()); u.setEmail(r.email().toLowerCase().trim());
  u.setPassword(encoder.encode(r.password())); u.setRole(Role.STUDENT); users.save(u);
  return ResponseEntity.ok(response(u));
 }
 @PostMapping("/login")
 public ResponseEntity<?> login(@RequestBody AuthRequest r) {
  var user=users.findByEmail(r.email()==null?"":r.email().toLowerCase()).orElse(null);
  if(user==null || !encoder.matches(r.password()==null?"":r.password(),user.getPassword()))
   return ResponseEntity.status(401).body(Map.of("message","Invalid email or password."));
  return ResponseEntity.ok(response(user));
 }
 private AuthResponse response(User u){ return new AuthResponse(jwt.generate(u),u.getName(),u.getEmail(),u.getRole().name()); }
}
