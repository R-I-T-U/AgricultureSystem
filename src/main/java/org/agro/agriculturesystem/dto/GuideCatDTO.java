package org.agro.agriculturesystem.dto;

import lombok.Data;

@Data
public class GuideCatDTO {
    public String name;
    public String description;
    public int guidesCount;
    public String status;
    public String iconClass;
}
