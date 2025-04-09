package org.agro.agriculturesystem.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GuideDTO {
    public String name;
    public String description;
    public int guidesCount = 0;
    public String status;
    public String iconClass;
}
