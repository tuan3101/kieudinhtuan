package com.example.qunldanhb; // (Nhớ đổi tên gói)

import android.content.DialogInterface; // --- MỚI
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog; // --- MỚI
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationBarView;
import java.util.ArrayList;

// --- THÊM 2 "implements" MỚI ---
public class MainActivity extends AppCompatActivity
        implements NavigationBarView.OnItemSelectedListener, ContactAdapter.OnDeleteClickListener {

    RecyclerView recyclerView;
    ContactAdapter contactAdapter;
    ArrayList<Contact> contactList; // Danh sách đầy đủ
    ArrayList<Contact> contactListFiltered; // Danh sách hiển thị
    EditText etSearch;
    FloatingActionButton fabAdd;
    BottomNavigationView bottomNavView;

    ActivityResultLauncher<Intent> addContactLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ánh xạ View
        recyclerView = findViewById(R.id.recycler_view);
        etSearch = findViewById(R.id.et_search);
        fabAdd = findViewById(R.id.fab_add);
        bottomNavView = findViewById(R.id.bottom_nav_view);

        // Khởi tạo danh sách
        contactList = new ArrayList<>();
        contactListFiltered = new ArrayList<>(); // Khởi tạo

        // Thiết lập RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        // Adapter SỬ DỤNG DANH SÁCH LỌC
        contactAdapter = new ContactAdapter(contactListFiltered, this);
        recyclerView.setAdapter(contactAdapter);

        // --- KẾT NỐI "CẦU NỐI" XÓA ---
        contactAdapter.setOnDeleteClickListener(this);

        // Tải danh bạ
        loadContacts();

        // Đăng ký Trình nhận kết quả (Launcher)
        addContactLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == RESULT_OK) {
                            loadContacts(); // Tải lại danh sách sau khi thêm
                        }
                    }
                });

        // Sự kiện click nút (+)
        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AddContactActivity.class);
                addContactLauncher.launch(intent);
            }
        });

        // --- THÊM SỰ KIỆN TÌM KIẾM ---
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                contactAdapter.getFilter().filter(s);
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Thêm sự kiện cho 4 nút dưới
        bottomNavView.setOnItemSelectedListener(this);
        bottomNavView.setSelectedItemId(R.id.nav_contacts);
    }

    // Hàm tải danh bạ
    private void loadContacts() {
        contactList = ContactManager.getContacts(this); // Lấy danh sách đầy đủ
        contactListFiltered.clear();
        contactListFiltered.addAll(contactList); // Cập nhật danh sách lọc
        contactAdapter.updateList(contactList); // Cập nhật Adapter
    }

    // Hàm xử lý sự kiện 4 nút dưới
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.nav_contacts) {
            Toast.makeText(this, "Bạn đang ở màn hình Danh bạ", Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.nav_favorites) {
            Toast.makeText(this, "Mở màn hình Ưa thích", Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.nav_recent) {
            Toast.makeText(this, "Mở màn hình Gần đây", Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.nav_keypad) {
            Toast.makeText(this, "Mở màn hình Bàn phím", Toast.LENGTH_SHORT).show();
            return true;
        }
        return false;
    }

    // --- HÀM XỬ LÝ SỰ KIỆN XÓA (TỪ "CẦU NỐI") ---
    @Override
    public void onDeleteClick(int position) {
        // Lấy contact từ danh sách ĐÃ LỌC
        Contact contactToDelete = contactListFiltered.get(position);

        // Tạo hộp thoại xác nhận
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận Xóa")
                .setMessage("Bạn có chắc chắn muốn xóa " + contactToDelete.getName() + "?")
                .setIcon(R.drawable.ic_delete)
                .setPositiveButton("Xóa", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // 1. Xóa khỏi SharedPreferences
                        ContactManager.deleteContact(MainActivity.this, contactToDelete);

                        // 2. Tải lại danh sách từ SharedPreferences
                        loadContacts();

                        // 3. (Tùy chọn) Lọc lại nếu đang tìm kiếm
                        etSearch.setText(etSearch.getText());

                        Toast.makeText(MainActivity.this, "Đã xóa: " + contactToDelete.getName(), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}