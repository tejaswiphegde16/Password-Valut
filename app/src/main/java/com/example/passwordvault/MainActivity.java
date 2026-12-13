package com.example.passwordvault;

import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "VaultPrefs";
    private static final String KEY_MASTER_PIN = "master_pin";

    private DatabaseHelper dbHelper;
    private CipherStrategy cipher;

    private ListView listView;
    private Button btnAdd;

    private List<Credential> credentialList;
    private ArrayAdapter<Credential> adapter;
    private String activePin = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        cipher = new XorCipher(); // Polymorphism: interface reference, concrete object

        listView = findViewById(R.id.listViewCredentials);
        btnAdd = findViewById(R.id.btnAddCredential);

        credentialList = new ArrayList<>();
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                credentialList
        );
        listView.setAdapter(adapter);

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddCredentialDialog();
            }
        });

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Credential selected = credentialList.get(position);
                showCredentialDetailsDialog(selected);
            }
        });

        showMasterPinDialog();
    }

    private void showMasterPinDialog() {
        final SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        final String savedPin = prefs.getString(KEY_MASTER_PIN, null);
        final boolean isFirstLaunch = (savedPin == null);

        final EditText inputPin = new EditText(this);
        inputPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        inputPin.setHint("Enter 4+ digit PIN");

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isFirstLaunch ? "Create Master PIN" : "Enter Master PIN");
        builder.setView(inputPin);
        builder.setCancelable(false);

        builder.setPositiveButton("Unlock", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String enteredPin = inputPin.getText().toString().trim();

                if (enteredPin.isEmpty()) {
                    Toast.makeText(MainActivity.this, "PIN cannot be empty", Toast.LENGTH_SHORT).show();
                    showMasterPinDialog();
                    return;
                }

                if (isFirstLaunch) {
                    prefs.edit().putString(KEY_MASTER_PIN, enteredPin).apply();
                    activePin = enteredPin;
                    Toast.makeText(MainActivity.this, "Master PIN saved!", Toast.LENGTH_SHORT).show();
                    loadCredentials();
                } else if (enteredPin.equals(savedPin)) {
                    activePin = enteredPin;
                    loadCredentials();
                } else {
                    Toast.makeText(MainActivity.this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
                    showMasterPinDialog();
                }
            }
        });

        builder.show();
    }

    private void showAddCredentialDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_credential, null);

        final EditText etSite = dialogView.findViewById(R.id.etSiteName);
        final EditText etUsername = dialogView.findViewById(R.id.etUsername);
        final EditText etPassword = dialogView.findViewById(R.id.etPassword);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Credential");
        builder.setView(dialogView);

        builder.setPositiveButton("Save", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String site = etSite.getText().toString().trim();
                String username = etUsername.getText().toString().trim();
                String plainPassword = etPassword.getText().toString().trim();

                if (site.isEmpty() || username.isEmpty() || plainPassword.isEmpty()) {
                    Toast.makeText(MainActivity.this, "All fields are required", Toast.LENGTH_SHORT).show();
                    return;
                }

                String encryptedPassword = cipher.encrypt(plainPassword, activePin);
                Credential credential = new Credential(site, username, encryptedPassword);

                if (dbHelper.addCredential(credential)) {
                    Toast.makeText(MainActivity.this, "Saved!", Toast.LENGTH_SHORT).show();
                    loadCredentials();
                } else {
                    Toast.makeText(MainActivity.this, "Database error", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        builder.show();
    }

    private void showCredentialDetailsDialog(final Credential credential) {
        String decryptedPassword = cipher.decrypt(credential.getEncryptedPassword(), activePin);

        String message = "Username: " + credential.getUsername()
                + "\nPassword: " + decryptedPassword
                + "\n\nStored (Encrypted): " + credential.getEncryptedPassword();

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(credential.getSiteName());
        builder.setMessage(message);

        builder.setPositiveButton("Close", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        builder.setNegativeButton("Delete", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dbHelper.deleteCredential(credential.getId());
                Toast.makeText(MainActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                loadCredentials();
            }
        });

        builder.show();
    }

    private void loadCredentials() {
        credentialList.clear();
        credentialList.addAll(dbHelper.getAllCredentials());
        adapter.notifyDataSetChanged();
    }
}
