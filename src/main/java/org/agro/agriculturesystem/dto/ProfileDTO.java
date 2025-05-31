package org.agro.agriculturesystem.dto;

import lombok.Data;

@Data
public class ProfileDTO {
    private Long id;
    private String phone;
    private String location;
    private String experience;
    private String profileImage;
    private String specialization;
    private Long userId;
}
