package com.collegeportal.dto;
import com.collegeportal.model.*;
import java.time.LocalDateTime;
public record DocumentResponse(Long id, String title, String documentType, String description,
 String originalFileName, long fileSize, DocumentStatus status, String reviewComment,
 LocalDateTime submittedAt, LocalDateTime reviewedAt, String studentName, String studentEmail,
 String reviewerName) {
 public static DocumentResponse from(PortalDocument d) {
  return new DocumentResponse(d.getId(),d.getTitle(),d.getDocumentType(),d.getDescription(),
   d.getOriginalFileName(),d.getFileSize(),d.getStatus(),d.getReviewComment(),d.getSubmittedAt(),
   d.getReviewedAt(),d.getStudent().getName(),d.getStudent().getEmail(),
   d.getReviewer()==null?null:d.getReviewer().getName());
 }
}
