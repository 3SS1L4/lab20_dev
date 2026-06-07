package com.example.lab20.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.lab20.databinding.ItemContactBinding;
import com.example.lab20.model.Contact;
import java.util.Objects;

public class ContactAdapter extends ListAdapter<Contact, ContactAdapter.ContactViewHolder> {

    public ContactAdapter() {
        super(new DiffUtil.ItemCallback<Contact>() {
            @Override
            public boolean areItemsTheSame(@NonNull Contact oldItem, @NonNull Contact newItem) {
                // Correction : Utilisation de Objects.equals pour éviter le crash (NullPointerException)
                return Objects.equals(oldItem.getPhone(), newItem.getPhone());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Contact oldItem, @NonNull Contact newItem) {
                return Objects.equals(oldItem.getName(), newItem.getName()) &&
                       Objects.equals(oldItem.getPhone(), newItem.getPhone()) &&
                       Objects.equals(oldItem.getSource(), newItem.getSource());
            }
        });
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemContactBinding binding = ItemContactBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ContactViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class ContactViewHolder extends RecyclerView.ViewHolder {
        private final ItemContactBinding binding;

        public ContactViewHolder(ItemContactBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Contact contact) {
            if (contact != null) {
                binding.tvName.setText(contact.getName() != null ? contact.getName() : "Inconnu");
                binding.tvPhone.setText(contact.getPhone() != null ? contact.getPhone() : "");
                binding.tvSource.setText(contact.getSource() != null ? contact.getSource() : "mobile");
            }
        }
    }
}
