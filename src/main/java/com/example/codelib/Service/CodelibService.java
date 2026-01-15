package com.example.codelib.Service;

import java.util.List;

import com.example.codelib.Model.Book;
import com.example.codelib.Model.Member;
import com.example.codelib.Model.NewRegistrationData;
import com.example.codelib.Model.RentalData;
import com.example.codelib.Model.RentalForm;

public interface CodelibService {
    // ログイン時
    Member login(int id,String pass);
    // 書籍検索
    List<Book> selectBookList(String bname,String author);
    // 書籍id指定
    Book selectBook(int id);
    // 会員情報取り出し
    Member getMember(int id);
    // 会員情報更新
    void updateMember(int id,Member member);
    // 会員新規登録
    void insertMenber(Member member);
    // 同意チェック
    NewRegistrationData agree(NewRegistrationData data);
    // 貸出履歴
    List<RentalForm>getRentList(int id,boolean tf);
    // Memberキャスト
    Member newRegistrationData2member(NewRegistrationData data);

    //★メソッドの追加
    //本の貸し出し
    void addRent(RentalData rent);
    void rentBookOn(int bid);
}
