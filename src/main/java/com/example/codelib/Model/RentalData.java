package com.example.codelib.Model;

import java.time.LocalDate;
import lombok.Data;

@Data
public class RentalData {

    // カラム名(物理名) : 変数名(Java) : 備考(論理名)
    private int mid;          // 会員ID (外部キー: Member)
    private int bid;          // 書籍ID (外部キー: Book)
    private LocalDate checkoutday; // 貸出日
    private LocalDate returnday;   // 返却日 (nullの場合は未返却)
    
    
}