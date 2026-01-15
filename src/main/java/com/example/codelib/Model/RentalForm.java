package com.example.codelib.Model;

import java.time.LocalDate;
import lombok.Data;

@Data
public class RentalForm {
    private String bname;
    private LocalDate rentDate;
    private LocalDate retDate;
}
