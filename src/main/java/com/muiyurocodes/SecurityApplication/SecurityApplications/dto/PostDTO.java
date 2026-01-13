package com.muiyurocodes.SecurityApplication.SecurityApplications.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//Used in POst API responses
// Why needed? Maps post fields for API consumers.
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PostDTO {
    private Long id;
    private String title;
    private String description;
}
