package com.example.smartcontactmanager;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartcontactmanager.AppDatabase;
import com.example.smartcontactmanager.Contact;
import com.example.smartcontactmanager.ContactAdapter;
import com.example.smartcontactmanager.R;

import java.util.concurrent.Executors;

public class DisplayContactsFragment extends Fragment {

    private ContactAdapter adapter;
    private AppDatabase db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_display, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ContactAdapter();
        recyclerView.setAdapter(adapter);

        db = AppDatabase.getInstance(getContext());
        db.contactDao().getAllContacts().observe(getViewLifecycleOwner(), contacts -> {
            adapter.setContacts(contacts);
        });
        importContactsFromPhone();

        return view;
    }

    private void importContactsFromPhone() {
        Executors.newSingleThreadExecutor().execute(() -> {
            ContentResolver resolver = requireContext().getContentResolver();
            Cursor cursor = resolver.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    null, null, null, null);

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    @SuppressLint("Range") String name = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
                    @SuppressLint("Range") String phone = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
                    db.contactDao().insertContact(new Contact(name, phone));
                }
                cursor.close();
            }
        });
    }
}