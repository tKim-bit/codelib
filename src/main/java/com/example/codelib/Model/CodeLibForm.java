package com.example.codelib.Model;

import lombok.Data;

@Data
public class CodeLibForm {
    // HTMLの input name="bookId" に対応。必須入力のためStringで受け取るのが一般的です。
    private String bookId;
}