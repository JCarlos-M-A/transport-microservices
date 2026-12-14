package com.mobility.transport.assignment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AttachmentRepository extends JpaRepository<Attachment, UUID> {
    boolean existsByAssignmentIdAndType(UUID assignmentId, AttachmentType type);

    Optional<Attachment> findByAssignmentIdAndType(UUID assignmentId, AttachmentType type);
}

