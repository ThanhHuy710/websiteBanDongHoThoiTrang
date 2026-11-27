package com.stu.edu.vn.Backend.infrastructure.utils;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PasswordGenerator {

    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL_CHARACTERS = "!@#$%^&*()-_=+[]{}|;:,.<>?";

    private static final String ALL_CHARACTERS = LOWERCASE + UPPERCASE + DIGITS + SPECIAL_CHARACTERS;
    
    // Sử dụng SecureRandom để đảm bảo an toàn mật mã học
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Tạo mật khẩu ngẫu nhiên với độ dài chỉ định.
     * Đảm bảo luôn có ít nhất 1 chữ thường, 1 chữ hoa, 1 số và 1 ký tự đặc biệt.
     * 
     * @param length Độ dài mật khẩu mong muốn (tối thiểu là 4)
     * @return Chuỗi mật khẩu ngẫu nhiên
     */
    public static String generateRandomPassword(int length) {
        if (length < 4) {
            throw new IllegalArgumentException("Độ dài mật khẩu tối thiểu phải là 4 ký tự.");
        }

        StringBuilder password = new StringBuilder(length);

        // 1. Đảm bảo có ít nhất 1 ký tự của mỗi loại
        password.append(LOWERCASE.charAt(RANDOM.nextInt(LOWERCASE.length())));
        password.append(UPPERCASE.charAt(RANDOM.nextInt(UPPERCASE.length())));
        password.append(DIGITS.charAt(RANDOM.nextInt(DIGITS.length())));
        password.append(SPECIAL_CHARACTERS.charAt(RANDOM.nextInt(SPECIAL_CHARACTERS.length())));

        // 2. Điền các ký tự còn lại một cách ngẫu nhiên từ tổng hợp tất cả các tập ký tự
        for (int i = 4; i < length; i++) {
            password.append(ALL_CHARACTERS.charAt(RANDOM.nextInt(ALL_CHARACTERS.length())));
        }

        // 3. Xáo trộn ngẫu nhiên chuỗi mật khẩu để tránh quy luật (thường -> hoa -> số -> đặc biệt) nằm ở đầu
        return shuffleString(password.toString());
    }

    /**
     * Hàm phụ trợ dùng để trộn ngẫu nhiên các ký tự trong một chuỗi.
     */
    private static String shuffleString(String input) {
        List<Character> characters = new ArrayList<>();
        for (char c : input.toCharArray()) {
            characters.add(c);
        }
        Collections.shuffle(characters, RANDOM);
        
        StringBuilder shuffledResult = new StringBuilder(characters.size());
        for (char c : characters) {
            shuffledResult.append(c);
        }
        return shuffledResult.toString();
    }
}
