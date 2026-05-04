package com.example.practice52;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    // SharedPreferences
    private SharedPreferences sharedPreferences;
    private EditText usernameEditText;
    private TextView usernameDisplayTextView;
    private static final String PREFS_NAME = "UserPrefs";
    private static final String KEY_USERNAME = "username";

    // SQLite
    private EditText nameInput, phoneInput, emailInput, addressInput;
    private Button saveButton, updateButton, deleteButton, findButton;
    private RecyclerView contactsList;
    private DatabaseHelper dbHelper;
    private List<Contact> contacts;
    private ContactAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ----- SharedPreferences -----
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        usernameEditText = findViewById(R.id.usernameEditText);
        usernameDisplayTextView = findViewById(R.id.usernameDisplayTextView);
        Button saveUsernameButton = findViewById(R.id.saveUsernameButton);
        Button getUsernameButton = findViewById(R.id.getUsernameButton);
        Button updateUsernameButton = findViewById(R.id.updateUsernameButton);
        Button deleteUsernameButton = findViewById(R.id.deleteUsernameButton);

        getUsername(); // отобразить сохранённое имя при старте

        saveUsernameButton.setOnClickListener(v -> saveUsername());
        getUsernameButton.setOnClickListener(v -> getUsername());
        updateUsernameButton.setOnClickListener(v -> updateUsername());
        deleteUsernameButton.setOnClickListener(v -> deleteUsername());

        // ----- SQLite -----
        nameInput = findViewById(R.id.name_input);
        phoneInput = findViewById(R.id.phone_input);
        emailInput = findViewById(R.id.email_input);
        addressInput = findViewById(R.id.address_input);
        saveButton = findViewById(R.id.save_button);
        updateButton = findViewById(R.id.update_button);
        deleteButton = findViewById(R.id.delete_button);
        findButton = findViewById(R.id.find_button);
        contactsList = findViewById(R.id.contacts_list);

        dbHelper = new DatabaseHelper(this);
        contacts = dbHelper.getAllContacts();
        adapter = new ContactAdapter(contacts);
        contactsList.setLayoutManager(new LinearLayoutManager(this));
        contactsList.setAdapter(adapter);

        // Обработчики SQLite
        saveButton.setOnClickListener(v -> addContact());
        deleteButton.setOnClickListener(v -> deleteContact());
        findButton.setOnClickListener(v -> findContact());
        updateButton.setOnClickListener(v -> updateContact());
    }

    // ========== SharedPreferences методы ==========
    private void saveUsername() {
        String username = usernameEditText.getText().toString().trim();
        if (username.isEmpty()) {
            Toast.makeText(this, "Введите имя пользователя", Toast.LENGTH_SHORT).show();
            return;
        }
        sharedPreferences.edit().putString(KEY_USERNAME, username).apply();
        Toast.makeText(this, "Имя сохранено", Toast.LENGTH_SHORT).show();
        getUsername();
    }

    private void getUsername() {
        String username = sharedPreferences.getString(KEY_USERNAME, "не задано");
        usernameDisplayTextView.setText("Текущее имя: " + username);
        if (!username.equals("не задано")) {
            usernameEditText.setText(username);
        } else {
            usernameEditText.setText("");
        }
    }

    private void updateUsername() {
        String newUsername = usernameEditText.getText().toString().trim();
        if (newUsername.isEmpty()) {
            Toast.makeText(this, "Введите новое имя", Toast.LENGTH_SHORT).show();
            return;
        }
        sharedPreferences.edit().putString(KEY_USERNAME, newUsername).apply();
        Toast.makeText(this, "Имя обновлено", Toast.LENGTH_SHORT).show();
        getUsername();
    }

    private void deleteUsername() {
        sharedPreferences.edit().remove(KEY_USERNAME).apply();
        Toast.makeText(this, "Имя удалено", Toast.LENGTH_SHORT).show();
        getUsername();
    }

    // ========== SQLite методы ==========
    private void addContact() {
        String name = nameInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Имя и телефон обязательны", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.addContact(new Contact(0, name, phone, email, address))) {
            Toast.makeText(this, "Контакт сохранен!", Toast.LENGTH_SHORT).show();
            clearContactFields();
            refreshContactsList();
        } else {
            Toast.makeText(this, "Ошибка при сохранении", Toast.LENGTH_SHORT).show();
        }
    }

    private void findContact() {
        String phone = phoneInput.getText().toString().trim();
        if (phone.isEmpty()) {
            Toast.makeText(this, "Введите телефон для поиска", Toast.LENGTH_SHORT).show();
            return;
        }
        Contact contact = dbHelper.findContact(phone);
        if (contact != null) {
            nameInput.setText(contact.getName());
            phoneInput.setText(contact.getPhone());
            emailInput.setText(contact.getEmail());
            addressInput.setText(contact.getAddress());
            Toast.makeText(this, "Контакт найден: " + contact.getName(), Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Контакт не найден", Toast.LENGTH_SHORT).show();
            clearContactFields();
        }
    }

    private void updateContact() {
        String oldPhone = phoneInput.getText().toString().trim();
        String newName = nameInput.getText().toString().trim();
        String newPhone = phoneInput.getText().toString().trim();
        String newEmail = emailInput.getText().toString().trim();
        String newAddress = addressInput.getText().toString().trim();

        if (oldPhone.isEmpty() || newName.isEmpty() || newPhone.isEmpty()) {
            Toast.makeText(this, "Заполните имя и телефон", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.updateContact(oldPhone, newName, newPhone, newEmail, newAddress)) {
            Toast.makeText(this, "Контакт обновлен!", Toast.LENGTH_SHORT).show();
            clearContactFields();
            refreshContactsList();
        } else {
            Toast.makeText(this, "Контакт не найден или ошибка", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteContact() {
        String phone = phoneInput.getText().toString().trim();
        if (phone.isEmpty()) {
            Toast.makeText(this, "Введите телефон для удаления", Toast.LENGTH_SHORT).show();
            return;
        }
        if (dbHelper.deleteContact(phone)) {
            Toast.makeText(this, "Контакт удален!", Toast.LENGTH_SHORT).show();
            clearContactFields();
            refreshContactsList();
        } else {
            Toast.makeText(this, "Контакт не найден", Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshContactsList() {
        contacts.clear();
        contacts.addAll(dbHelper.getAllContacts());
        adapter.notifyDataSetChanged();
    }

    private void clearContactFields() {
        nameInput.setText("");
        phoneInput.setText("");
        emailInput.setText("");
        addressInput.setText("");
    }
}