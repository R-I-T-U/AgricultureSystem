package org.agro.agriculturesystem.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class ProfileDTO {
    private Long id;
    private String fullName;
    private String phone;
    private String experience;
    private MultipartFile profileImage;
    private String specialization;
    private int userId;
}
