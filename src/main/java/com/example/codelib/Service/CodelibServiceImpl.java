package com.example.codelib.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.codelib.DAO.CodeLibDao;
import com.example.codelib.Model.Book;
import com.example.codelib.Model.Member;
import com.example.codelib.Model.NewRegistrationData;
import com.example.codelib.Model.RentalData;
import com.example.codelib.Model.RentalForm;

@Service
public class CodelibServiceImpl implements CodelibService{
    private final CodeLibDao codelibDao;
    public CodelibServiceImpl(CodeLibDao codeLibDao){
        this.codelibDao=codeLibDao;
    }

    @Override
    public Member login(int id,String pass){
        // ログイン
        Member user=codelibDao.getLogin(id, pass);
        if(user==null){
            System.out.println("IDかパスワードが違います");
        }
        return user;
    }
    @Override
    public List<Book> selectBookList(String bname,String author){
        // 書籍検索
        List<Book>list=codelibDao.selectBookList(bname, author);
        if(list.size()==0){
            System.out.println("該当書籍がありません");
        }else{
            System.out.println("該当書籍数:"+list.size());
        }
        return list;
    }
    @Override
    public Book selectBook(int id){
        // 書籍id指定
        Book book=codelibDao.selectBook(id);
        return book;
    }
    @Override
    public Member getMember(int id){
        // 会員情報取り出し
        Member user=codelibDao.getMember(id);
        return user;
    }
    @Override
    public void updateMember(int id,Member member){
        // 会員情報更新
        int result=codelibDao.updateMenber(id, member);
        System.out.println(result+"件更新しました");
    }

    @Override
    public void insertMenber(Member member){
        // 会員新規登録
        int result=codelibDao.insertMenber(member);
        System.out.println(result+"件追加しました");
    }
    @Override
    public NewRegistrationData agree(NewRegistrationData data){
        // 同意チェック
        data.setAgreement(true);
        return data;
    }

    // 貸出履歴
    public List<RentalForm>getRentList(int id, boolean tf){
        List<RentalForm>list=codelibDao.getRentalData(id,tf);
        return list;
    }

    // Memberキャスト
    @Override
    public Member newRegistrationData2member(NewRegistrationData data){
        Member member=new Member();
        member.setMid(Integer.parseInt(data.getLoginId()));
        member.setPasswords(data.getPassword());
        member.setMname(data.getName());
        member.setEmail(data.getEmail());
        member.setPostcode(data.getZipcode());
        member.setAddress(data.getAddress());
        member.setPhone(data.getPhone());
        member.setStaffflag(false);
        member.setDel(false);
        return member;
    }

    //追加メソッド
    public void addRent(RentalData rent){
        codelibDao.addRent(rent);
    }

    public void rentBookOn(int bid){
        codelibDao.rentBookOn(bid);
    }
}
