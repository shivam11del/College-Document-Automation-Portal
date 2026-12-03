package com.collegeportal.dto;
import com.collegeportal.model.DocumentStatus;
public record ReviewRequest(DocumentStatus status, String reviewComment) {}
