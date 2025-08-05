package com.example.leaverequest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApproveRejectRequestDto {
    private boolean approved;
    
    @NotBlank(message = "Nhận xét không được để trống")
    private String comments;
}
