package org.agro.agriculturesystem.dto;

import lombok.Data;

@Data
public class GuideCatDTO {
    private String name;
    private String description;
    private int guidesCount;
    private String status;
    private String iconClass;
    private String slug;

}
