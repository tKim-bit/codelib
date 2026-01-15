package com.example.codelib.Model;

import lombok.Data;

@Data
public class Member {
    private int mid;
    private String passwords;
    private String mname;
    private String email;
    private int postcode;
    private String address;
    private int phone;
    private boolean staffflag;
    private boolean del;
}
