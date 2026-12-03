package com.collegeportal.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
public class PortalDocument {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false) private String title;
    @Column(nullable=false) private String documentType;
    @Column(length=1000) private String description;
    @Column(nullable=false) private String originalFileName;
    @Column(nullable=false) private String storedFileName;
    @Column(nullable=false) private String contentType;
    private long fileSize;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private DocumentStatus status = DocumentStatus.PENDING;
    @Column(length=2000) private String reviewComment;
    private LocalDateTime submittedAt = LocalDateTime.now();
    private LocalDateTime reviewedAt;

    @ManyToOne(optional=false) @JoinColumn(name="student_id")
    private User student;
    @ManyToOne @JoinColumn(name="reviewer_id")
    private User reviewer;

    public Long getId(){return id;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getDocumentType(){return documentType;} public void setDocumentType(String v){documentType=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getOriginalFileName(){return originalFileName;} public void setOriginalFileName(String v){originalFileName=v;}
    public String getStoredFileName(){return storedFileName;} public void setStoredFileName(String v){storedFileName=v;}
    public String getContentType(){return contentType;} public void setContentType(String v){contentType=v;}
    public long getFileSize(){return fileSize;} public void setFileSize(long v){fileSize=v;}
    public DocumentStatus getStatus(){return status;} public void setStatus(DocumentStatus v){status=v;}
    public String getReviewComment(){return reviewComment;} public void setReviewComment(String v){reviewComment=v;}
    public LocalDateTime getSubmittedAt(){return submittedAt;}
    public LocalDateTime getReviewedAt(){return reviewedAt;} public void setReviewedAt(LocalDateTime v){reviewedAt=v;}
    public User getStudent(){return student;} public void setStudent(User v){student=v;}
    public User getReviewer(){return reviewer;} public void setReviewer(User v){reviewer=v;}
}
