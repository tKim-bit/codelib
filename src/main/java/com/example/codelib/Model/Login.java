package com.example.codelib.Model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class Login {
    private int loginId;

    @NotBlank(message = "パスワードを入力してください")
    private String password;
}
