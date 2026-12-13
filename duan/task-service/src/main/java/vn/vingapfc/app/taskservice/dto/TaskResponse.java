
package vn.vingapfc.app.taskservice.dto;

import java.util.UUID;

public record TaskResponse(
        UUID id,
        UUID projectId,
        String title,
        String description,
        String statusCode) {
}
