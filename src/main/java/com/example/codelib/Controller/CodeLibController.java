package com.example.codelib.Controller;

import java.time.LocalDate;
// import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.codelib.Model.SearchForm;
import com.example.codelib.Service.CodelibService;
import com.example.codelib.Service.UserService;
import com.example.codelib.Model.Book;
import com.example.codelib.Model.CodeLibForm;
import com.example.codelib.Model.Login;
import com.example.codelib.Model.Member;
import com.example.codelib.Model.NewRegistrationData;
import com.example.codelib.Model.RentalData;
import com.example.codelib.Model.RentalForm;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/codelib")
public class CodeLibController {
    private final CodelibService codelibService;
    private final UserService userService;
    public CodeLibController(CodelibService codelibService,UserService userService){
        this.codelibService=codelibService;
        this.userService=userService;
    }

    @Autowired
    HttpSession session;

        // 画面①の表示: メールアドレス入力
    @GetMapping("/reset-password")
    public String showEmailForm() {
        return "password_reset";
    }
    @GetMapping("/forgot-password")
    public String passReset1(){
        return "password_reset";
    }
    // 画面②の表示: 認証キー入力
    @GetMapping("/reset-password/auth")
    public String showAuthForm(@RequestParam(value = "email", required = false) String email, Model model) {
        if (StringUtils.hasText(email)) {
            model.addAttribute("email", email);
        }
        return "password_reset2";
    }

    // 画面③の表示: 新しいパスワード設定
    @GetMapping("/reset-password/new")
    public String showNewPasswordForm() {
        return "password_reset3";
    }

    /**
     * 画面①の「次へ」ボタン処理。メールアドレスを検証し、認証キーを生成・送信。
     */
    @PostMapping("/reset-password/send-key")
    public String sendAuthKey(@RequestParam("email") String email, Model model) {

        // 1. 必須チェック
        if (!StringUtils.hasText(email)) {
            model.addAttribute("error", "メールアドレスが正しく入力されていません");
            return "password_reset"; 
        }

        // 2. メールアドレスの形式チェック
        String emailPattern = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
        if (!email.matches(emailPattern)) {
            model.addAttribute("error", "メールアドレスの形式が正しくありません"); 
            return "password_reset"; 
        }

        // 3. 認証キーを生成し、メールアドレスとキーをUserServiceに保存
        String generatedKey = userService.generateAndSendAuthKey(email);

        System.out.println("DEBUG: 生成された認証キー: " + generatedKey);

        // 成功したら画面②へリダイレクト
        return "redirect:/codelib/reset-password/auth?email=" + email;
    }
    
    // -------------------------------------------------------------
    // 認証キーの再送処理 (Ajax GETリクエスト)
    // -------------------------------------------------------------
    /**
     * 画面②からAjaxで呼び出される認証キー再送処理。
     */
    @GetMapping("/reset-password/resend")
    @ResponseBody
    public String resendAuthKey() {
        // 1. ユーザーのメールアドレスを取得
        String targetEmail = userService.getStoredEmail(); 

        // 2. 認証キーを再生成し、DB更新とメール送信を実行
        String generatedKey = userService.generateAndSendAuthKey(targetEmail);

        System.out.println("DEBUG: 認証キー再送処理を実行。新しいキー: " + generatedKey);
        
        // クライアント側のJavaScriptに成功を伝達
        return "success";
    }
    // -------------------------------------------------------------

    /**
     * 画面②の「次へ」ボタン処理。認証キーを検証し、パスワード設定画面へ遷移。
     */
    @PostMapping("/reset-password/verify")
    public String verifyAuthKey(
        @RequestParam("authKey") String authKey, 
        @RequestParam("email") String emailToVerify,
        Model model) {

        // 1. 認証キーの必須チェック (前回の修正案を適用)
        if (!StringUtils.hasText(authKey)) {
            model.addAttribute("error", "認証キーを入力してください"); 
            model.addAttribute("email", emailToVerify);
            return "password_reset2"; 
        }

        // 2. セッション情報の必須チェック
        if (!StringUtils.hasText(emailToVerify)) {
            model.addAttribute("error", "セッション情報が不正です。最初からやり直してください");
            return "password_reset2"; 
        }

        // 3. UserServiceでキーの検証
        if (!userService.verifyAuthKey(emailToVerify, authKey)) {
            model.addAttribute("error", "認証キーが正しくありません");
            model.addAttribute("email", emailToVerify);
            return "password_reset2";
        }

        // 認証成功したら画面③へリダイレクト
        return "redirect:/codelib/reset-password/new";
    }

    /**
     * 画面③の「設定する」ボタン処理。新しいパスワードの検証とDB更新。
     */
    @PostMapping("/reset-password/complete")
    public String completeReset(@RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            Model model) {

        // 1. 必須チェック (未入力の場合、不一致エラーで統一)
        if (!StringUtils.hasText(newPassword) || !StringUtils.hasText(confirmPassword)) {
            model.addAttribute("error", "パスワードが一致しません");
            return "password_reset3";
        }

        // 2. 一致チェック
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "パスワードが一致しません"); 
            return "password_reset3";
        }

        // 3. 長さチェック (8文字未満または16文字超過の場合)
        int length = newPassword.length();
        if (length < 8 || length > 16) {
            // ★ 修正箇所: エラーメッセージのキーを 'error' に統一し、HTML側で表示できるようにする
            model.addAttribute("error", "パスワードは8文字以上16文字以下です"); 
            return "password_reset3";
        }

        // 4. パスワードのハッシュ化とDB更新処理
        String hashedPassword = userService.hashPassword(newPassword);
        String targetEmail = userService.getLastVerifiedEmail();

        if (userService.updatePassword(targetEmail, hashedPassword)) {
            System.out.println("DEBUG: パスワード更新成功。");
        } else {
            // DB更新失敗などのエラー処理
            model.addAttribute("error", "パスワードの更新に失敗しました。時間をおいて再度お試しください。");
            return "password_reset3";
        }

        // データベース更新成功後、ログイン画面へリダイレクト
        return "redirect:/codelib/";
    }

    // =================================================================
    // ★ 「戻る」ボタンの処理 (リダイレクト)
    // =================================================================

    // 画面②から画面①へ戻る
    @GetMapping("/reset-password/back-to-email")
    public String backToEmail() {
        return "redirect:/codelib/reset-password";
    }

    /**
     * 画面③(パスワード設定)から戻るボタンを押した際に、画面②(認証キー入力)に戻る処理
     */
    @GetMapping("/reset-password/back-to-auth")
    public String backToAuth() {
        return "redirect:/codelib/reset-password/auth?email=" + userService.getLastVerifiedEmail();
    }

    // ログイン画面
    @GetMapping("/")
    public String login(Model model){
        System.out.println(">>>>>>>>>>>>>>>>>codelib/");
        Login login=new Login();
        model.addAttribute("loginForm",login);
       
        return "login";
    }
    @PostMapping("/login")
    public String loginCheck(
            // 1. th:object="loginForm" を @Validated で受け取る
            @Validated @ModelAttribute("loginForm") Login login,
            // 2. @Validated の結果を BindingResult で受け取る
            BindingResult result,
            Model model) {
        System.out.println("codelib/login");

        // --- バリデーションチェック (空欄など) ---
        if (result.hasErrors()) {
            model.addAttribute("errorMessage", true);
            return "login";
        }
        // --- サービスによる認証 ---
        Member member = codelibService.login(login.getLoginId(), login.getPassword());
        // --- 認証失敗 (ID/PWが違う, 該当メンバーなし) ---
        if (member == null) {
            model.addAttribute("errorMessage", true);
            return "login";
        }

        // --- 認証成功 ---
        session.setAttribute("loggedInUser", member); 
        // /menue へリダイレクト (GETリクエストが再発生)
        System.out.println("redirect:/codelib/menue");
        return "redirect:/codelib/menue";
    }
    // ユーザーメニュー
    @GetMapping("/menue")
    public String userMenu() {
        Member member=(Member)session.getAttribute("loggedInUser");
        System.out.println(member.getMname());
        return "usermenu"; 
    }
    // 貸出画面表示
    @GetMapping("/rental")
    public String showRentalForm(Model model) {
        // 初回表示時
        model.addAttribute("error", null); 
        model.addAttribute("bookId", null);
        return "kashidasigamen";
    }
    @PostMapping("/rentalPost") 
    public String showRentalForm(@RequestParam("id") int id, Model model) {
        model.addAttribute("bookId", id);
        model.addAttribute("error", null);
        model.addAttribute("rentalCount", 1); 
        return "kashidasigamen";
    }
    // 貸出決定処理
     @PostMapping("/check_rental")
    public String checkRental(
        // CodeLibForm クラスを使って入力値を一度に受け取るように修正
        @ModelAttribute CodeLibForm form, 
        Model model) 
    {
        // Formから値を取得
        String bookIdStr = form.getBookId();

        // ------------------ 必須入力チェック ------------------
        if (bookIdStr == null || bookIdStr.trim().isEmpty()) {
            model.addAttribute("error", "※本のidを入力して下さい");
            model.addAttribute("bookId", bookIdStr);
            return "kashidasigamen";
        }
        
        int bookId;
        try {
            bookId = Integer.parseInt(bookIdStr.trim());
        } catch (NumberFormatException e) {
            model.addAttribute("error", "※本のidは数値を入力してください");
            model.addAttribute("bookId", bookIdStr);
            return "kashidasigamen";
        }
        Book book=codelibService.selectBook(bookId);
        if(book==null){
            model.addAttribute("error", "※該当の書籍がありません");
            model.addAttribute("bookId", bookIdStr);
            return "kashidasigamen";
        }
        //※bookのデータが存在したら、そのret項目を見て貸出中がfalseだったら貸出可能なのでは？？？？？？
        System.out.println(">>>>>>>>>>>>>>>>>>>>>>>>>>...貸出中？＞" + book.getRet());
        if(book.getRet()==true){
            model.addAttribute("error", "※該当の書籍は貸出中です");
            model.addAttribute("bookId", bookIdStr);
            return "kashidasigamen";
        }
        // 在庫がある場合: 貸出・返却確認画面へ遷移
        //※ここで貸し出ししなくてはならないのでは？？？？？？(以下、データセットからメソッドの呼び出しまで記述しました)
        RentalData rentalData=new RentalData();
        Member member=(Member)session.getAttribute("loggedInUser");
        rentalData.setMid(member.getMid());
        rentalData.setBid(book.getBid());
        LocalDate ldt = LocalDate.now();
        rentalData.setCheckoutday(ldt);
        codelibService.addRent(rentalData);

        // ※書籍をレンタルしたら、書籍のフラグをonにする必要があります
        codelibService.rentBookOn(bookId);
        session.setAttribute("currentRentalBookId", bookId);
        session.setAttribute("currentRentalBookName", book.getBname());
        return "redirect:/codelib/member_management_2";
    }
    
    //貸出履歴画面表示

    @SuppressWarnings("unused")
    @GetMapping("/lending_status") 
    public String getLendingStatus(HttpSession session, Model model) {
        Member member=(Member)session.getAttribute("loggedInUser");
        System.out.println("................................"+ member.getMname());

        if(member==null){
            return "redirect:/codelib/";
        }

        try {
            List<RentalForm> returnedList = codelibService.getRentList(member.getMid(),true);
            System.out.println(">>>>>>>>>>>>>>>>>>>>>>>>>>.returndList件数：" + returnedList.size());
            List<RentalForm> unreturnedList = codelibService.getRentList(member.getMid(),false);
            
            model.addAttribute("memberName", member.getMname());
            model.addAttribute("memberId", member.getMid());
            model.addAttribute("returnedList", returnedList);
            model.addAttribute("unreturnedList", unreturnedList);
            
            return "kashidasirireki"; 
            
        } catch (Exception e) {
            System.out.println("error:貸出履歴の取得に失敗しました。:"+e);
            return "redirect:/codelib/menue";
        }
    }

    //貸出履歴画面「戻る」ボタン処理

    @GetMapping("/process_history_back")
    public String processHistoryBack() {
        Member member=(Member)session.getAttribute("loggedInUser");
        if (member == null) {
             return "redirect:/codelib/"; 
        }
        
        try {
            return "redirect:/codelib/menue";
        } catch (Exception e) {
            System.out.println("エラー："+e);
            return "redirect:/codelib/menue";
        }
    }
    
    //ユーザーメニュー画面表示
    
    @GetMapping("/user_menu")
    public String userMenu(Model model) {
        return "usermenu"; 
    }

    //会員管理②画面の表示

    @GetMapping("/member_management_2")
    public String memberManagement2(Model model) {
        System.out.println(">>>>>>>>>>>>>>>>>>>>>>>0.ok");
        Member member=(Member)session.getAttribute("loggedInUser");
        System.out.println(">>>>>>>>>>>>>>>>>>>>>>>1.ok");

        try {
            List<RentalForm> unreturnedList = codelibService.getRentList(member.getMid(), false);
            System.out.println(">>>>>>>>>>>>>>>>>>>>>>>2.ok");
            int rentalCount = unreturnedList.size(); 
            System.out.println(">>>>>>>>>>>>>>>>>>>>>>>3.ok");

            model.addAttribute("memberName", member.getMname());
            model.addAttribute("memberId", member.getMid());
            model.addAttribute("unreturnedList", unreturnedList);
            model.addAttribute("newRentalCount", rentalCount);
            System.out.println(">>>>>>>>>>>>>>>>>>>>>>>4.ok");

            return "kashidasihenkyaku";            
        } catch (Exception e) {
            // return "error_page";
            System.out.println(">>>>>>>>>>>>>>>エラー："+e);
            return "redirect:/codelib/";
        }
    }

    //貸出・返却確認画面「ユーザーメニュー」ボタンの処理
    
    @GetMapping("/user_menu_staff")
    public String redirectToStaffMenu() {
        return "redirect:/codelib/menue"; 
    }

    //新規登録画面
    @PostMapping("/regist")
    public String registName(@ModelAttribute("registForm")NewRegistrationData member,Model model) {
        NewRegistrationData data=new NewRegistrationData();
        data.setAgreement(false);
        model.addAttribute("data", data);
        return "newRegistration";
    }

    //利用規約画面表示
    @GetMapping("/term")
    public String termName(Model model) {
        return "terms";
    }

    //新規登録画面から確認画面へ遷移
    @PostMapping("/confim")
    public String confimName(@Validated @ModelAttribute("registForm")NewRegistrationData member,BindingResult result,Model model){
        session.setAttribute("member", member);
        if(result.hasErrors()){
            model.addAttribute("registForm",member);
            return "newRegistration";
        }
        model.addAttribute("name", member.getName());
        model.addAttribute("loginId",member.getLoginId());
        model.addAttribute("password",member.getPassword());
        model.addAttribute("password",member.getPassword());
        model.addAttribute("confirmPassword",member.getConfirmPassword());
        model.addAttribute("email",member.getEmail());
        model.addAttribute("zipcode",member.getZipcode());
        model.addAttribute("address",member.getAddress());
        model.addAttribute("phone",member.getPhone());
        model.addAttribute("agreement",member.getAgreement());
        return "confirmation";
            
    }
    //新規登録確認からログイン画面に遷移
    @PostMapping("/complete")
    public String postMethodName() {
        NewRegistrationData data=(NewRegistrationData)session.getAttribute("member");
        // memberのMemberキャスト
        Member member=codelibService.newRegistrationData2member(data);
        //Daoの呼び出し
        codelibService.insertMenber(member);

        return "redirect:/codelib/";
    }
    //新規登録から利用規約画面へ遷移
    @PostMapping("/term")
    public String termName(@ModelAttribute("registForm")NewRegistrationData data) {
        session.setAttribute("member", data);
        return "terms";
    }


    //新規登録画面へ戻る
    @PostMapping("/back")
    public String backtoName(Model model){
        NewRegistrationData data=(NewRegistrationData)session.getAttribute("member");
        data.setAgreement(false);
        model.addAttribute("data", data);
        return "newRegistration";
    }
    //利用規約からボタンクリック
    @PostMapping("/backtoterms")
    public String backtermsName(Model model){
        NewRegistrationData data=(NewRegistrationData)session.getAttribute("member");
    data.setAgreement(true);
    model.addAttribute("data", data);
    return "newRegistration";
    }
    //同意しなかった場合
    @PostMapping("/backtotermsn")
    public String backtermsNamen(Model model){
        NewRegistrationData data=(NewRegistrationData)session.getAttribute("member");
        data.setAgreement(false);
        model.addAttribute("data", data);
        return "newRegistration";
    }
    @GetMapping("/search")
    String search(Model model){
        // ログイン時、ユーザーidをsessionに確保しておく
        Member member=(Member)session.getAttribute("loggedInUser");
        int userId=member.getMid();

        session.setAttribute("userId",userId);


        SearchForm searchForm=new SearchForm();
        model.addAttribute("searchForm",searchForm);
        return "search";
    }

    @PostMapping("/returnMenue")
    String returnMenue(){
        return "redirect:/codelib/menue";
    }

    @PostMapping("/searchResult")
    public String searchResult(@ModelAttribute("searchForm") SearchForm searchForm,
            BindingResult bindingResult,Model model) {
        String author = (searchForm.getAuthor() != null) ? searchForm.getAuthor() : "";
        String title = (searchForm.getTitle() != null) ? searchForm.getTitle() : "";
        if (author.isEmpty() && title.isEmpty()) {
            bindingResult.reject(
                "global.search.empty",
                "著者検索、書籍名検索のどちらか一方に値を入力してください。");
            model.addAttribute("searchForm",searchForm);
            return "search";
        }
        session.setAttribute("searchAuthor", author);
        session.setAttribute("searchTitle", title);
        
        // ここでDAOを実行し、bListを取得する
        List<Book>bList=codelibService.selectBookList(title, author);
        
        session.setAttribute("bList", bList);
        return "redirect:/codelib/showSearchResult";
    }
    @GetMapping("/showSearchResult")
    public String showSearchResult(Model model) {
        model.addAttribute("author", session.getAttribute("searchAuthor"));
        model.addAttribute("title", session.getAttribute("searchTitle"));
        @SuppressWarnings("unchecked")
        List<Book> bList = (List<Book>) session.getAttribute("bList");
        model.addAttribute("bList", bList);
        return "searchResult";
    }

    @PostMapping("/returnSearch")
    String returnSearch(){
        return "redirect:/codelib/search";
    }

    @GetMapping("/detail/{bid}")
    String detail(@PathVariable("bid")int bid,Model model){
        // DAO/Searviceを呼び出す
        Book book=codelibService.selectBook(bid);
        model.addAttribute("book",book);
        return "bookDetail";
    }

    @PostMapping("/returnSearchResult")
    String returnSearchResult(){
        return "redirect:/codelib/showSearchResult";
    }

    @GetMapping("/member_edit")
    String memberData(Model model){
// DAOで取り出す
        Member member=(Member)session.getAttribute("loggedInUser");

        model.addAttribute("member",member);

        return "memberData";
    }

    @PostMapping("/updateData")
    String updateData(@ModelAttribute("member")Member member){
        // DAOで更新
        Member member0=(Member)session.getAttribute("loggedInUser");
        int userId=(int)member0.getMid();
        codelibService.updateMember(userId, member);

        return "redirect:/codelib/menue";
    }
}
