package com.example.codelib.Service;

import org.springframework.stereotype.Service;
import java.util.Random;

@Service
public class UserService {

    // 認証キーの一時保存用 (本来はDBやセッションに保存すべき)
    private String storedAuthKey;
    private String storedEmail;

    // 最後に認証が成功したメールアドレスを保存
    private String lastVerifiedEmail;

    // --- 認証キーの生成・保存・送信 (仮) ---
    public String generateAndSendAuthKey(String email) {
        // 1. ランダムなキーを生成 (6桁)
        String key = String.format("%06d", new Random().nextInt(999999));

        // 2. キーとメールアドレスをメモリに一時保存
        this.storedAuthKey = key;
        this.storedEmail = email; // 次の画面の検証のために必要

        // 【本来】ここでJavaMailSenderなどを使ってメールを送信する処理が入る

        // デバッグ用にキーを返します
        return key;
    }

    // --- 認証キーの検証 ---
    public boolean verifyAuthKey(String email, String inputKey) {
        // 認証キーの一致、かつ、メールアドレスの一致を確認
        if (inputKey.equals(this.storedAuthKey) && email.equals(this.storedEmail)) {

            // 認証成功: 最後に検証成功したメールアドレスとして保存
            this.lastVerifiedEmail = email;

            // 一時キーはクリア（セキュリティのため）
            this.storedAuthKey = null;
            this.storedEmail = null;
            return true;
        }
        return false;
    }

    // ★ エラーを解消するメソッド 1: 認証キー生成時に保存したメールアドレスを返す
    public String getStoredEmail() {
        // 認証キーの検証に必要なメールアドレスを返します
        // ※ 本来はセッション管理などを行う必要がありますが、ここではメモリに保存した値を返します
        return this.storedEmail;
    }

    // ★ エラーを解消するメソッド 2: 最後に検証が成功したメールアドレスを返す
    public String getLastVerifiedEmail() {
        // パスワード更新時に、どのユーザーのパスワードを更新するか特定するために使われます
        return this.lastVerifiedEmail;
    }

    // --- パスワードのハッシュ化（暗号化） ---
    public String hashPassword(String rawPassword) {
        // 【重要】実際にはSpring SecurityのBCryptPasswordEncoderを使います。
        // ここでは、処理が実行されたことを確認するために、「_HASH」を付加します。
        return rawPassword + "_HASH";
    }

    // --- パスワードのDB更新 (仮) ---
    public boolean updatePassword(String email, String hashedPassword) {

        // 【本来】
        // 1. emailを使って mid (会員ID) を特定する
        // 2. MemberRepository.updatePassword(mid, hashedPassword) を呼び出す

        // デバッグ出力
        System.out.println("DB MOCK: パスワード更新実行 -> Email: " + email + ", New Hash: " + hashedPassword);

        // 処理が実行されたと仮定して true を返します
        return true;
    }
}