package com.example.codelib.DAO;

import java.util.List;

import com.example.codelib.Model.Author;
import com.example.codelib.Model.Book;
import com.example.codelib.Model.Member;
import com.example.codelib.Model.Publish;
import com.example.codelib.Model.RentalData;
import com.example.codelib.Model.RentalForm;

public interface CodeLibDao {
    Member getMember(int id);
    Member getLogin(int id,String pass);
    int insertMenber(Member member);
    int updateMenber(int id,Member member);
    List<Book>selectBookList(String bname,String author);
    Book selectBook(int id);
    List<RentalForm>getRentalData(int id,boolean rent);
    int addRent(RentalData rent);

    int delMenber(int id);
    List<Book>getBookList();
    List<Book>selectBookList_pid(int pid);
    List<Book>selectBookList_aid(int aid);
    int insertBook(Book book);
    int updateBook(Book book);
    int delBook(int bid);
    boolean returnBook(int mid,int bid);
    List<Author>getAuthorList();
    Author selectAuthor_aid(int aid);
    int insertAuthor(Author author);
    int updateAuthor(Author author);
    List<Publish>getPublishList();
    int insertPublish(Publish publish);
    int updatePublish(Publish publish);

    //メソッドの追加
    //書籍のレンタルフラグをonにするメソッド
    int rentBookOn(int bid);
}
