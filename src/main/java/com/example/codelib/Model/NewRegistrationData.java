package com.example.codelib.Model;

import lombok.Data;

@Data
public class NewRegistrationData {
    private String loginId;
    private String password;
    private String confirmPassword;
    private String name;
    private String email;
    private int zipcode;
    private String address;
    private int phone;
    private Boolean agreement;
}
