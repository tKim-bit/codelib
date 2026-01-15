package com.example.codelib.DAO;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.codelib.Model.Author;
import com.example.codelib.Model.Book;
import com.example.codelib.Model.Member;
import com.example.codelib.Model.Publish;
import com.example.codelib.Model.RentalData;
import com.example.codelib.Model.RentalForm;

@Repository
public class CodeLibDaoImpl implements CodeLibDao{

    private final JdbcTemplate jdbcTemplate;

    public CodeLibDaoImpl(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate=jdbcTemplate;
    }
    
    @Override
    public Member getMember(int id){
        String sql="SELECT * FROM membertb WHERE mid = ?";
        Map<String,Object>result=jdbcTemplate.queryForMap(sql,id);
        Member member=new Member();
        member.setMid((int)result.get("mid"));
        member.setPasswords((String)result.get("passwords"));
        member.setMname((String)result.get("mname"));
        member.setEmail((String)result.get("email"));
        member.setPostcode((int)result.get("postcode"));
        member.setAddress((String)result.get("address"));
        member.setPhone((int)result.get("phone"));
        member.setStaffflag((boolean)result.get("staffflag"));
        member.setDel((boolean)result.get("del"));
        return member;
    }

    @Override
    public Member getLogin(int id,String pass){
        // 正解
        String sql="SELECT * FROM membertb WHERE mid = ? AND passwords = ? AND del = ?";
        List<Map<String,Object>>resultList=jdbcTemplate.queryForList(sql,id,pass,0);
        int size=resultList.size();
        if(size==0){
            return null;
        }
        Member member=new Member();
        member.setMid((int)resultList.get(0).get("mid"));
        member.setPasswords((String)resultList.get(0).get("passwords"));
        member.setMname((String)resultList.get(0).get("mname"));
        member.setEmail((String)resultList.get(0).get("email"));
        member.setPostcode((int)resultList.get(0).get("postcode"));
        member.setAddress((String)resultList.get(0).get("address"));
        member.setPhone((int)resultList.get(0).get("phone"));
        member.setStaffflag((boolean)resultList.get(0).get("staffflag"));
        member.setDel((boolean)resultList.get(0).get("del"));
        return member;
    }

    @Override
    public int insertMenber(Member member){
        String sql="INSERT INTO membertb(mid,passwords,mname,email,postcode,address,phone,staffflag,del) VALUES(?,?,?,?,?,?,?,?,?)";

        return jdbcTemplate.update(sql,member.getMid(),member.getPasswords(),
            member.getMname(),member.getEmail(),member.getPostcode(),member.getAddress(),
            member.getPhone(),member.isStaffflag(),member.isDel());
    }

    @Override
    public int updateMenber(int id,Member member){
        String sql="UPDATE membertb SET mname=?,email=?,postcode=?,address=?,phone=? WHERE mid=?";
        return jdbcTemplate.update(sql,member.getMname(),member.getEmail(),member.getPostcode(),
            member.getAddress(),member.getPhone(),member.getMid());
    }

    @Override
    public List<Book>selectBookList(String bname,String author){
        System.out.println(">>>>>>>>>>>>>>>."+ bname + ":" + author);
        String sql="SELECT bid,bname,publish,author,storage,ret "
        +"FROM booktb b "
        +"JOIN publishtb p ON b.pid=p.pid "
        +"JOIN authortb a ON b.aid=a.aid WHERE ";
        if(bname!=null&&!bname.isEmpty()){
            sql+="b.bname=? AND ";
        }
        if(author!=null&&!author.isEmpty()){
            sql+="a.author=? AND ";
        }
        sql+="b.del=?";
        List<Map<String,Object>>resultList;
        if(bname!=null&&!bname.isEmpty()&&author!=null&&!author.isEmpty()){
            resultList=jdbcTemplate.queryForList(sql,bname,author,0);
        }else if(bname!=null&&!bname.isEmpty()){
            resultList=jdbcTemplate.queryForList(sql,bname,0);
        }else if(author!=null&&!author.isEmpty()){
            resultList=jdbcTemplate.queryForList(sql,author,0);
        }else{
            resultList=jdbcTemplate.queryForList(sql,0);
        }
        System.out.println(">>>>>>>>>>>>>>>"+sql);
        List<Book>list=new ArrayList<>();
        for(Map<String,Object>result:resultList){
            Book book=new Book();
            book.setBid((int)result.get("bid"));
            book.setBname((String)result.get("bname"));
            book.setPublish((String)result.get("publish"));
            book.setAuthor((String)result.get("author"));
            book.setStorage((int)result.get("storage"));
            book.setRet((Boolean)result.get("ret"));
            book.setDel(false);
            list.add(book);
            System.out.println(">>>>>>>>>>>>>>>"+book.getBname());
        }
        return list;
    }

    @Override
    public Book selectBook(int id){
        String sql="SELECT bid,bname,publish,author,storage,ret "
        +"FROM booktb b "
        +"JOIN publishtb p ON b.pid=p.pid "
        +"JOIN authortb a ON b.aid=a.aid "
        +"WHERE b.bid=? AND b.del=?";
        List<Map<String,Object>>resultList;
        resultList=jdbcTemplate.queryForList(sql,id,0);
        if(resultList.size()==0){
            return null;
        }
        System.out.println(">>>>>>>>>>>>>>>>>>>>>"+sql);
        Map<String,Object>result=resultList.get(0);
        Book book=new Book();
        book.setBid((int)result.get("bid"));
        book.setBname((String)result.get("bname"));
        book.setPublish((String)result.get("publish"));
        book.setAuthor((String)result.get("author"));
        book.setStorage((int)result.get("storage"));
        book.setRet((Boolean)result.get("ret"));
        book.setDel(false);
        return book;
    }

    @Override
    public List<RentalForm>getRentalData(int id,boolean rent){
        String sql="SELECT bname,checkoutday,returnday "
        +"FROM rentaltb r "
        +"JOIN booktb b ON r.bid=b.bid "
        +"WHERE r.mid=? AND ";
        if(rent){//true=返却済み
            sql+="r.returnday IS NOT NULL";
        }else{
            sql+="r.returnday IS NULL";
        }
        List<Map<String,Object>>resultList=jdbcTemplate.queryForList(sql,id);
        List<RentalForm>list=new ArrayList<>();
        for(Map<String,Object>result:resultList){
            RentalForm rentData=new RentalForm();
            rentData.setBname((String)result.get("bname"));
            Object checkoutDayObj = result.get("checkoutday");
            if (checkoutDayObj instanceof Date) {
        // java.sql.Date の場合、toLocalDate()で変換
                rentData.setRentDate(((Date) checkoutDayObj).toLocalDate());
            } else if (checkoutDayObj instanceof LocalDate) {
        // すでに LocalDate の場合、そのままキャスト
                rentData.setRentDate((LocalDate) checkoutDayObj);
            }
            if (rent) {
                Object returnDayObj = result.get("returnday");
                if (returnDayObj instanceof Date) {
                    // java.sql.Date の場合、toLocalDate()で変換
                    rentData.setRetDate(((Date) returnDayObj).toLocalDate());
                } else if (returnDayObj instanceof LocalDate) {
                    // すでに LocalDate の場合、そのままキャスト
                    rentData.setRetDate((LocalDate) returnDayObj);
                }
            }
            list.add(rentData);
        }
        return list;
    }


    // スタッフ
    @Override
    public int delMenber(int id){
        String sql="UPDATE membertb SET del=? WHERE mid=?";
        return jdbcTemplate.update(sql,true);
    }
    @Override
    public List<Book>getBookList(){
        String sql="SELECT bid,bname,publish,author,storage,ret "
        +"FROM booktb b "
        +"JOIN publishtb p ON b.pid=p.pid "
        +"JOIN authortb a ON b.aid=a.aid WHERE b.del=?";
        List<Map<String,Object>>resultList=jdbcTemplate.queryForList(sql,0);
        List<Book>list=new ArrayList<>();
        for(Map<String,Object>result:resultList){
            Book book=new Book();
            book.setBid((int)result.get("bid"));
            book.setBname((String)result.get("bname"));
            book.setPublish((String)result.get("publish"));
            book.setAuthor((String)result.get("author"));
            book.setStorage((int)result.get("storage"));
            book.setRet((Boolean)result.get("ret"));
            book.setDel(false);
            list.add(book);
        }
        return list;
    }

    @Override
    public List<Book>selectBookList_pid(int pid){
        String sql="SELECT bid,bname,publish,author,storage,ret "
        +"FROM booktb b "
        +"JOIN publishtb p ON b.pid=p.pid "
        +"JOIN authortb a ON b.aid=a.aid WHERE b.del=? AND b.pid=?";
        List<Map<String,Object>>resultList=jdbcTemplate.queryForList(sql,0,pid);
        List<Book>list=new ArrayList<>();
        for(Map<String,Object>result:resultList){
            Book book=new Book();
            book.setBid((int)result.get("bid"));
            book.setBname((String)result.get("bname"));
            book.setPublish((String)result.get("publish"));
            book.setAuthor((String)result.get("author"));
            book.setStorage((int)result.get("storage"));
            book.setRet((Boolean)result.get("ret"));
            book.setDel(false);
            list.add(book);
        }
        return list;
    }
    @Override
    public List<Book>selectBookList_aid(int aid){
        String sql="SELECT bid,bname,publish,author,storage,ret "
        +"FROM booktb b "
        +"JOIN publishtb p ON b.pid=p.pid "
        +"JOIN authortb a ON b.aid=a.aid WHERE b.del=? AND b.aid=?";
        List<Map<String,Object>>resultList=jdbcTemplate.queryForList(sql,0,aid);
        List<Book>list=new ArrayList<>();
        for(Map<String,Object>result:resultList){
            Book book=new Book();
            book.setBid((int)result.get("bid"));
            book.setBname((String)result.get("bname"));
            book.setPublish((String)result.get("publish"));
            book.setAuthor((String)result.get("author"));
            book.setStorage((int)result.get("storage"));
            book.setRet((Boolean)result.get("ret"));
            book.setDel(false);
            list.add(book);
        }
        return list;
    }
    @Override
    public int insertBook(Book book){
        String sql="INSERT INTO booktb(pid,bname,aid,storage,ret,del) VALUES(?,?,?,?,?,?)";
        return jdbcTemplate.update(sql,book.getPid(),book.getBname(),book.getAid(),
            book.getStorage(),book.getRet(),0);
    }
    @Override
    public int updateBook(Book book){
        String sql="UPDATE booktb SET pid=?,bname=?,aid=?,storage=?,ret=?,del=? WHERE bid=?";
        return jdbcTemplate.update(sql,book.getPid(),book.getBname(),book.getAid(),
            book.getStorage(),book.getRet(),0,book.getBid());
    }
    @Override
    public int delBook(int bid){
        String sql="UPDATE booktb SET del=? WHERE bid=?";
        return jdbcTemplate.update(sql,true,bid);
    }
    @Override
    public boolean returnBook(int mid,int bid){
        String sql="UPDATE booktb SET ret=? WHERE bid=?";
        int check1=jdbcTemplate.update(sql,true,bid);
        sql="UPDATE rentaltb SET returnday=? WHERE bid=? AND mid=?";
        LocalDate date=LocalDate.now();
        int check2=jdbcTemplate.update(sql,date,bid,mid);
        if(check1==1&&check2==1){
            return true;
        }else{
            return false;
        }
    }
    @Override
    public List<Author>getAuthorList(){
        String sql="SELECT * FROM authortb";
        List<Map<String,Object>>resultList=jdbcTemplate.queryForList(sql);
        List<Author>list=new ArrayList<>();
        for(Map<String,Object>result:resultList){
            Author author=new Author();
            author.setAid((int)result.get("aid"));
            author.setAuthor((String)result.get("author"));
            list.add(author);
        }
        return list;
    }
    @Override
    public Author selectAuthor_aid(int aid){
        String sql="SELECT * FROM aid WHERE aid=?";
        Map<String,Object>result=jdbcTemplate.queryForMap(sql,aid);
        Author author=new Author();
        author.setAid((int)result.get("aid"));
        author.setAuthor((String)result.get("author"));
        return author;
    }
    @Override
    public int insertAuthor(Author author){
        String sql="INSERT INTO authortb(author) VALUES(?)";
        return jdbcTemplate.update(sql,author.getAuthor());
    }
    @Override
    public int updateAuthor(Author author){
        String sql="UPDATE authortb SET author=? WHERE aid=?";
        return jdbcTemplate.update(sql,author.getAuthor(),author.getAid());
    }
    @Override
    public List<Publish>getPublishList(){
        String sql="SELECT * FROM publishtb";
        List<Map<String,Object>>resultList=jdbcTemplate.queryForList(sql);
        List<Publish>list=new ArrayList<>();
        for(Map<String,Object>result:resultList){
            Publish publish=new Publish();
            publish.setPid((int)result.get("pid"));
            publish.setPublish((String)result.get("publish"));
            list.add(publish);
        }
        return list;
    }
    @Override
    public int insertPublish(Publish publish){
        String sql="INSERT INTO publishtb(publish) VALUES(?)";
        return jdbcTemplate.update(sql,publish.getPublish());
    }
    @Override
    public int updatePublish(Publish publish){
        String sql="UPDATE publishtb SET publish=? WHERE pid=?";
        return jdbcTemplate.update(sql,publish.getPublish(),publish.getPid());
    }

    @Override
        public int addRent(RentalData rent){
            String sql="INSERT INTO rentaltb(mid,bid,checkoutday,returnday) VALUES(?,?,?,?)";
            return jdbcTemplate.update(sql,rent.getMid(),rent.getBid(),rent.getCheckoutday(),rent.getReturnday());
        }

    // メソッドの追加
    public int rentBookOn(int bid){
        String sql="UPDATE booktb set ret=1 WHERE bid=?";
        return jdbcTemplate.update(sql,bid);
    }
    
}
