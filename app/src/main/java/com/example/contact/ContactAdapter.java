package com.example.contact;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.VH> {
    private final List<Contact> data;

    public ContactAdapter(List<Contact> data) {
        this.data = data;
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contact, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH h, int pos) {
        Contact p = data.get(pos);
        if (p.avatarUri != null && !p.avatarUri.isEmpty())
            h.iv.setImageURI(Uri.parse(p.avatarUri));
        else
            h.iv.setImageResource(R.drawable.ic_launcher_foreground);

        h.tvName.setText(p.name);
        h.tvEmail.setText(p.email);
        h.tvDob.setText(p.dob);

        // Click listener to open ContactDetailActivity
        h.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ContactDetailActivity.class);
            intent.putExtra("id", p.id);
            intent.putExtra("name", p.name);
            intent.putExtra("dob", p.dob);
            intent.putExtra("email", p.email);
            intent.putExtra("avatar", p.avatarUri);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView iv;
        TextView tvName, tvEmail, tvDob;

        VH(View v) {
            super(v);
            iv = v.findViewById(R.id.ivRowAvatar);
            tvName = v.findViewById(R.id.tvRowName);
            tvEmail = v.findViewById(R.id.tvRowEmail);
            tvDob = v.findViewById(R.id.tvRowDob);
        }
    }
}