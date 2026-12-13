package com.mobility.transport.assignment;

public final class AssignmentMapper {
    private AssignmentMapper() {
    }

    public static AssignmentResponseDTO toResponse(Assignment assignment) {
        return new AssignmentResponseDTO(assignment.getId(), assignment.getOrder().getId(),
                assignment.getDriver().getId(), assignment.getAssignedAt());
    }

    public static AttachmentResponseDTO toResponse(Attachment attachment) {
        return new AttachmentResponseDTO(attachment.getId(), attachment.getType(),
                attachment.getOriginalName(), attachment.getContentType(),
                attachment.getSize(), attachment.getUploadedAt());
    }
}

