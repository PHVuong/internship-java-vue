
package vn.vingapfc.app.taskservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskRequest(

        @NotBlank @Size(max = 120) String title,

        @Size(max = 1000) String description,

        @NotBlank @Size(max = 20) String statusCode

) {
}
