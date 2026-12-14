package com.mobility.transport.assignment;

import com.mobility.transport.assignment.dtos.AssignmentListResponseDTO;
import com.mobility.transport.assignment.dtos.AssignmentResponseDTO;
import com.mobility.transport.assignment.dtos.AttachmentResponseDTO;

public final class AssignmentMapper {
    private AssignmentMapper() {
    }

    public static AssignmentResponseDTO toResponse(Assignment assignment) {
        return new AssignmentResponseDTO(   assignment.getId(), 
                                            assignment.getOrder().getId(),
                                            assignment.getDriver().getId(), 
                                            assignment.getAssignedAt());
    }

    public static AssignmentListResponseDTO toListResponse(
            Assignment assignment,
            String pdfFileName,
            String imageFileName) {
        return new AssignmentListResponseDTO(
                assignment.getId(),
                assignment.getOrder().getId(),
                assignment.getDriver().getId(),
                assignment.getAssignedAt(),
                pdfFileName,
                imageFileName);
    }

    public static AttachmentResponseDTO toResponse(Attachment attachment) {
        return new AttachmentResponseDTO(attachment.getId(), attachment.getType(),
                attachment.getOriginalName(), attachment.getContentType(),
                attachment.getSize(), attachment.getUploadedAt());
    }
}

