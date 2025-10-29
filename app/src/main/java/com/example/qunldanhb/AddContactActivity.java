package com.example.qunldanhb; // (Nhớ đổi tên gói)

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddContactActivity extends AppCompatActivity {

    EditText etName, etPhone, etEmail;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_contact);

        etName = findViewById(R.id.et_name);
        etPhone = findViewById(R.id.et_phone);
        etEmail = findViewById(R.id.et_email);
        btnSave = findViewById(R.id.btn_save);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveContact();
            }
        });
    }

    private void saveContact() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        // Kiểm tra đơn giản
        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Tên và Số điện thoại là bắt buộc", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tạo liên hệ mới
        Contact newContact = new Contact(name, phone, email);

        // Lưu vào SharedPreferences
        ContactManager.addContact(this, newContact);

        // Thông báo và kết thúc
        Toast.makeText(this, "Đã lưu liên hệ", Toast.LENGTH_SHORT).show();

        // Báo cho MainActivity biết để tải lại danh sách
        setResult(RESULT_OK);
        finish(); // Đóng màn hình này
    }
}