package com.collegeportal.controller;

import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(AccessDeniedException.class)
 ResponseEntity<?> denied(Exception e){return ResponseEntity.status(403).body(Map.of("message",e.getMessage()));}
 @ExceptionHandler(Exception.class)
 ResponseEntity<?> general(Exception e){return ResponseEntity.status(500).body(Map.of("message","Request could not be completed."));}
}
