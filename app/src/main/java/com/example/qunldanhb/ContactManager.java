package com.example.qunldanhb; // (Nhớ đổi tên gói)

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class ContactManager {

    private static final String PREFS_NAME = "ContactPrefs";
    private static final String CONTACTS_KEY = "contacts_json";
    private static Gson gson = new Gson();

    // Lấy danh sách liên hệ
    public static ArrayList<Contact> getContacts(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(CONTACTS_KEY, "[]");
        Type type = new TypeToken<ArrayList<Contact>>() {}.getType();
        return gson.fromJson(json, type);
    }

    // Lưu toàn bộ danh sách
    private static void saveContacts(Context context, ArrayList<Contact> contacts) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        String json = gson.toJson(contacts);
        editor.putString(CONTACTS_KEY, json);
        editor.apply();
    }

    // Thêm một liên hệ mới
    public static void addContact(Context context, Contact newContact) {
        ArrayList<Contact> contacts = getContacts(context);
        contacts.add(newContact);
        saveContacts(context, contacts);
    }

    // --- HÀM XÓA MỚI ---
    public static void deleteContact(Context context, Contact contactToDelete) {
        ArrayList<Contact> contacts = getContacts(context);

        // Tìm và xóa contact dựa trên SĐT (hoặc 1 ID duy nhất)
        // (Cách làm đơn giản, có thể không chính xác nếu trùng SĐT)
        Contact contactToRemove = null;
        for (Contact contact : contacts) {
            if (contact.getPhone().equals(contactToDelete.getPhone()) &&
                    contact.getName().equals(contactToDelete.getName())) {
                contactToRemove = contact;
                break;
            }
        }

        if (contactToRemove != null) {
            contacts.remove(contactToRemove);
            saveContacts(context, contacts); // Lưu lại danh sách sau khi xóa
        }
    }
}