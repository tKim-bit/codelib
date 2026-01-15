package com.example.codelib.Model;

import lombok.Data;

@Data
public class Book {
    private int bid;
    private int pid;
    private String bname="";
    private int aid;
    private int storage;
    private Boolean ret;
    private Boolean del;
    private String publish;
    private String author;
}
