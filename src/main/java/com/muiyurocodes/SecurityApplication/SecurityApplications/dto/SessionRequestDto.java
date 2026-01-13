package com.muiyurocodes.SecurityApplication.SecurityApplications.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SessionRequestDto {
    private Long id;
    private String refreshToken;
}
