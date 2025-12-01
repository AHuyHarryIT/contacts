package com.example.contact;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PersonAdapter extends RecyclerView.Adapter<PersonAdapter.VH> {
    private final List<Person> data;
    public PersonAdapter(List<Person> data) { this.data = data; }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_person, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH h, int pos) {
        Person p = data.get(pos);
        if (p.avatarUri != null && !p.avatarUri.isEmpty())
            h.iv.setImageURI(Uri.parse(p.avatarUri));
        else if (p.avatarRes != 0)
            h.iv.setImageResource(p.avatarRes);
        else
            h.iv.setImageResource(R.drawable.ic_launcher_foreground);

        h.tvName.setText(p.name);
        h.tvEmail.setText(p.email);
        h.tvDob.setText(p.dob);
    }

    @Override public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView iv; TextView tvName, tvEmail, tvDob;
        VH(View v) {
            super(v);
            iv = v.findViewById(R.id.ivRowAvatar);
            tvName = v.findViewById(R.id.tvRowName);
            tvEmail = v.findViewById(R.id.tvRowEmail);
            tvDob = v.findViewById(R.id.tvRowDob);
        }
    }
}