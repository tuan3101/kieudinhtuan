package com.example.qunldanhb; // (Nhớ đổi tên gói)

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> implements Filterable {

    private List<Contact> contactListFull; // Danh sách đầy đủ
    private List<Contact> contactListFiltered; // Danh sách đã lọc
    private Context context;

    private OnDeleteClickListener mListener; // Biến "cầu nối"

    // --- 1. ĐỊNH NGHĨA "CẦU NỐI" INTERFACE ---
    public interface OnDeleteClickListener {
        void onDeleteClick(int position);
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        mListener = listener;
    }
    // ---------------------------------------------

    public ContactAdapter(ArrayList<Contact> contactList, Context context) {
        this.contactListFiltered = contactList;
        this.contactListFull = new ArrayList<>(contactList);
        this.context = context;
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_contact, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        Contact contact = contactListFiltered.get(position);
        holder.tvName.setText(contact.getName());
        holder.tvPhone.setText(contact.getPhone());
        holder.tvEmail.setText(contact.getEmail());

        // --- 3. THÊM SỰ KIỆN CLICK CHO THÙNG RÁC ---
        holder.ivDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mListener != null) {
                    int currentPosition = holder.getAdapterPosition();
                    if (currentPosition != RecyclerView.NO_POSITION) {
                        mListener.onDeleteClick(currentPosition);
                    }
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return contactListFiltered.size();
    }

    // --- Code cho Bộ lọc (Tìm kiếm) (ĐÃ SỬA LỖI) ---
    @Override
    public Filter getFilter() {
        return contactFilter;
    }

    private Filter contactFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<Contact> filteredList = new ArrayList<>();

            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(contactListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (Contact item : contactListFull) {
                    if (item.getName().toLowerCase().contains(filterPattern)) {
                        filteredList.add(item);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            contactListFiltered.clear();
            contactListFiltered.addAll((List) results.values);
            notifyDataSetChanged();
        }
    };
    // ---------------------------------

    // --- 2. CẬP NHẬT VIEWHOLDER (Thêm ivDelete) ---
    public static class ContactViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPhone, tvEmail;
        ImageView ivDelete;

        public ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_name);
            tvPhone = itemView.findViewById(R.id.tv_phone);
            tvEmail = itemView.findViewById(R.id.tv_email);
            ivDelete = itemView.findViewById(R.id.iv_delete);
        }
    }

    // Hàm này để cập nhật dữ liệu từ SharedPreferences
    public void updateList(ArrayList<Contact> newList) {
        contactListFull = new ArrayList<>(newList);
        contactListFiltered = new ArrayList<>(newList);
        notifyDataSetChanged();
    }
}