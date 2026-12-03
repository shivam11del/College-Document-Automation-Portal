package com.collegeportal.controller;

import com.collegeportal.dto.*;
import com.collegeportal.model.*;
import com.collegeportal.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.*;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
 private final DocumentRepository documents; private final UserRepository users;
 @Value("${app.upload-dir}") private String uploadDir;
 public DocumentController(DocumentRepository documents, UserRepository users){this.documents=documents;this.users=users;}

 @GetMapping("/my")
 public List<DocumentResponse> mine(java.security.Principal principal) {
  User u=current(principal); return documents.findByStudentIdOrderBySubmittedAtDesc(u.getId()).stream().map(DocumentResponse::from).toList();
 }
 @GetMapping
 public List<DocumentResponse> all(java.security.Principal principal) {
  requireReviewer(current(principal));
  return documents.findAllByOrderBySubmittedAtDesc().stream().map(DocumentResponse::from).toList();
 }
 @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
 public ResponseEntity<?> upload(@RequestParam String title, @RequestParam String documentType,
   @RequestParam(required=false) String description, @RequestPart("file") MultipartFile file,
   java.security.Principal principal) throws Exception {
  User student=current(principal);
  if(student.getRole()!=Role.STUDENT) throw new AccessDeniedException("Only students can submit documents.");
  if(title.isBlank() || documentType.isBlank() || file.isEmpty())
   return ResponseEntity.badRequest().body(Map.of("message","Title, document type and file are required."));
  if(file.getSize()>10*1024*1024) return ResponseEntity.badRequest().body(Map.of("message","Maximum file size is 10 MB."));
  String contentType=file.getContentType()==null?"":file.getContentType();
  if(!Set.of("application/pdf","image/png","image/jpeg").contains(contentType))
   return ResponseEntity.badRequest().body(Map.of("message","Only PDF, PNG and JPG files are allowed."));
  Path dir=Paths.get(uploadDir).toAbsolutePath().normalize(); Files.createDirectories(dir);
  String stored=UUID.randomUUID().toString();
  Files.copy(file.getInputStream(),dir.resolve(stored),StandardCopyOption.REPLACE_EXISTING);
  PortalDocument d=new PortalDocument(); d.setTitle(title.trim()); d.setDocumentType(documentType);
  d.setDescription(description); d.setOriginalFileName(Paths.get(file.getOriginalFilename()==null?"document":file.getOriginalFilename()).getFileName().toString());
  d.setStoredFileName(stored); d.setContentType(contentType); d.setFileSize(file.getSize()); d.setStudent(student);
  return ResponseEntity.ok(DocumentResponse.from(documents.save(d)));
 }
 @GetMapping("/{id}/download")
 public ResponseEntity<Resource> download(@PathVariable Long id, java.security.Principal principal) throws Exception {
  User user=current(principal); PortalDocument d=documents.findById(id).orElseThrow();
  if(user.getRole()==Role.STUDENT && !d.getStudent().getId().equals(user.getId())) throw new AccessDeniedException("Not your document.");
  Path path=Paths.get(uploadDir).toAbsolutePath().normalize().resolve(d.getStoredFileName());
  Resource resource=new UrlResource(path.toUri());
  if(!resource.exists()) return ResponseEntity.notFound().build();
  return ResponseEntity.ok().contentType(MediaType.parseMediaType(d.getContentType()))
   .header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(d.getOriginalFileName()).build().toString())
   .body(resource);
 }
 @PatchMapping("/{id}/review")
 public ResponseEntity<?> review(@PathVariable Long id, @RequestBody ReviewRequest request,
   java.security.Principal principal) {
  User reviewer=current(principal); requireReviewer(reviewer);
  if(request.status()==null || request.status()==DocumentStatus.PENDING)
   return ResponseEntity.badRequest().body(Map.of("message","Choose APPROVED or REJECTED."));
  PortalDocument d=documents.findById(id).orElseThrow();
  d.setStatus(request.status()); d.setReviewComment(request.reviewComment());
  d.setReviewer(reviewer); d.setReviewedAt(LocalDateTime.now());
  return ResponseEntity.ok(DocumentResponse.from(documents.save(d)));
 }
 private User current(java.security.Principal p){return users.findByEmail(p.getName()).orElseThrow();}
 private void requireReviewer(User u){if(u.getRole()==Role.STUDENT) throw new AccessDeniedException("Faculty/Admin access required.");}
}
