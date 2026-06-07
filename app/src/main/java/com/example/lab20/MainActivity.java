package com.example.lab20;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lab20.adapter.ContactAdapter;
import com.example.lab20.databinding.ActivityMainBinding;
import com.example.lab20.model.Contact;
import com.example.lab20.network.ApiResponse;
import com.example.lab20.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private ContactAdapter adapter;
    private final List<Contact> localContacts = new ArrayList<>();

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) loadLocalContacts();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Système de diagnostic pour attraper l'erreur qui fait crash l'app
        try {
            binding = ActivityMainBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            setupRecyclerView();
            setupListeners();
            
            checkPermissionAndLoad();
            fetchRemoteContacts(); // Tente de charger ton contact ajouté manuellement
            
        } catch (Exception e) {
            Log.e("DEBUG_CRASH", "Erreur fatale", e);
            // Affiche l'erreur à l'écran pour que tu puisses me la donner
            Toast.makeText(this, "Crash: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setupRecyclerView() {
        adapter = new ContactAdapter();
        binding.rvContacts.setLayoutManager(new LinearLayoutManager(this));
        binding.rvContacts.setAdapter(adapter);
    }

    private void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(this::fetchRemoteContacts);
        binding.fabSync.setOnClickListener(v -> syncContacts());

        if (binding.searchView.getEditText() != null) {
            binding.searchView.getEditText().setOnEditorActionListener((v, actionId, event) -> {
                searchRemote(binding.searchView.getText().toString());
                binding.searchView.hide();
                return false;
            });
        }
    }

    private void checkPermissionAndLoad() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED) {
            loadLocalContacts();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.READ_CONTACTS);
        }
    }

    private void loadLocalContacts() {
        localContacts.clear();
        try (Cursor cursor = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                null, null, null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC")) {

            if (cursor != null) {
                int nIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
                int pIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);

                while (cursor.moveToNext()) {
                    if (nIdx != -1 && pIdx != -1) {
                        localContacts.add(new Contact(cursor.getString(nIdx), cursor.getString(pIdx)));
                    }
                }
            }
            adapter.submitList(new ArrayList<>(localContacts));
        } catch (Exception e) {
            Log.e("DEBUG_CRASH", "Erreur lecture contacts", e);
        }
    }

    private void fetchRemoteContacts() {
        binding.swipeRefresh.setRefreshing(true);
        RetrofitClient.getInstance().fetchAll().enqueue(new Callback<List<Contact>>() {
            @Override
            public void onResponse(@NonNull Call<List<Contact>> call, @NonNull Response<List<Contact>> response) {
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.submitList(response.body());
                } else {
                    Toast.makeText(MainActivity.this, "Serveur: Erreur " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Contact>> call, @NonNull Throwable t) {
                binding.swipeRefresh.setRefreshing(false);
                Log.e("DEBUG_CRASH", "Erreur réseau", t);
                Toast.makeText(MainActivity.this, "Erreur Réseau: Vérifiez l'IP et XAMPP", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void syncContacts() {
        if (localContacts.isEmpty()) {
            Toast.makeText(this, "Aucun contact à envoyer", Toast.LENGTH_SHORT).show();
            return;
        }
        binding.progressBar.setVisibility(View.VISIBLE);
        int total = localContacts.size();
        final int[] count = {0};

        for (Contact c : localContacts) {
            RetrofitClient.getInstance().uploadContact(c).enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    count[0]++;
                    if (count[0] == total) finalizeSync();
                }
                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    count[0]++;
                    if (count[0] == total) finalizeSync();
                }
            });
        }
    }

    private void finalizeSync() {
        binding.progressBar.setVisibility(View.GONE);
        Toast.makeText(this, "Synchronisation terminée", Toast.LENGTH_SHORT).show();
        fetchRemoteContacts();
    }

    private void searchRemote(String query) {
        binding.progressBar.setVisibility(View.VISIBLE);
        RetrofitClient.getInstance().search(query).enqueue(new Callback<List<Contact>>() {
            @Override
            public void onResponse(@NonNull Call<List<Contact>> call, @NonNull Response<List<Contact>> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.submitList(response.body());
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<Contact>> call, @NonNull Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }
}
