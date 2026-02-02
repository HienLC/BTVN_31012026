package com.usermanagement.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TodoRequest {
    @NotBlank(message = "Tiêu đề nhiệm vụ không được để trống")
    private String title;

    private String description;

    private boolean completed;
}
