package com.collegeportal.repository;
import com.collegeportal.model.PortalDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DocumentRepository extends JpaRepository<PortalDocument,Long> {
    List<PortalDocument> findByStudentIdOrderBySubmittedAtDesc(Long studentId);
    List<PortalDocument> findAllByOrderBySubmittedAtDesc();
}
