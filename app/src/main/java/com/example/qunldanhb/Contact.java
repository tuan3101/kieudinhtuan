package com.example.qunldanhb; // (Nhớ đổi tên gói cho đúng)

public class Contact {
    String name;
    String phone;
    String email;

    // --- ĐÂY LÀ HÀM CONSTRUCTOR BỊ THIẾU CỦA BẠN ---
    public Contact(String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }
    // ---------------------------------------------

    // Getters
    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }
}