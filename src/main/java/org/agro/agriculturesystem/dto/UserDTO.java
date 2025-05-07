package org.agro.agriculturesystem.dto;
// for request handling.

import lombok.Data;

import java.time.LocalDate;

@Data
public class UserDTO {
    private String name;
    private String email;
    private String password;
    private String confirmPassword;
    private String role = "user";
    private LocalDate joinedDate;
}
