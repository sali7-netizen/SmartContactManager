package com.example.smartcontactmanager;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.fragment.app.Fragment;

import com.example.smartcontactmanager.AppDatabase;
import com.example.smartcontactmanager.R;

import java.util.concurrent.Executors;

public class AddContactFragment extends Fragment {

    private EditText etName, etPhone;
    private AppDatabase db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add, container, false);

        etName = view.findViewById(R.id.etName);
        etPhone = view.findViewById(R.id.etPhone);
        Button btnSave = view.findViewById(R.id.btnSave);
        db = AppDatabase.getInstance(getContext());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String phone = etPhone.getText().toString();

            if (!name.isEmpty() && !phone.isEmpty()) {
                saveContact(name, phone);
            } else {
                Toast.makeText(getContext(), "يرجى ملء البيانات", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private void saveContact(String name, String phone) {
        Executors.newSingleThreadExecutor().execute(() -> {
            db.contactDao().insertContact(new Contact(name, phone));
            getActivity().runOnUiThread(() -> {
                sendNotification();
                etName.setText("");
                etPhone.setText("");
                Toast.makeText(getContext(), "تم الحفظ بنجاح", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void sendNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(getContext(), "CONTACT_NOTIFY")
                .setSmallIcon(android.R.drawable.ic_menu_save)
                .setContentTitle("تنبيه جديد")
                .setContentText("تم إضافة رقم جديد بنجاح")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(getContext());
        if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            notificationManager.notify(1, builder.build());
        }
    }
}