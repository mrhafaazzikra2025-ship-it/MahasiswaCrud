package com.example.mahasiswacrud;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.mahasiswacrud.adapter.MahasiswaAdapter;
import com.example.mahasiswacrud.api.ApiService;
import com.example.mahasiswacrud.api.RetrofitClient;
import com.example.mahasiswacrud.model.Mahasiswa;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvMahasiswa;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefresh;
    private FloatingActionButton fabAdd;

    private MahasiswaAdapter adapter;

    private ApiService apiService;

    private final ActivityResultLauncher<Intent> launcher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            loadData();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        initViews();

        setupRecyclerView();

        loadData();

        fabAdd.setOnClickListener(v -> {

            Intent intent =
                    new Intent(MainActivity.this,
                            AddEditActivity.class);

            launcher.launch(intent);
        });

        swipeRefresh.setOnRefreshListener(this::loadData);
    }

    private void initViews() {

        rvMahasiswa = findViewById(R.id.rv_mahasiswa);

        progressBar = findViewById(R.id.progress_bar);

        swipeRefresh = findViewById(R.id.swipe_refresh);

        fabAdd = findViewById(R.id.fab_add);

        apiService =
                RetrofitClient.getClient()
                        .create(ApiService.class);
    }

    private void setupRecyclerView() {

        adapter = new MahasiswaAdapter();

        adapter.setOnItemClickListener(
                new MahasiswaAdapter.OnItemClickListener() {

                    @Override
                    public void onEdit(Mahasiswa mahasiswa) {

                        Intent intent =
                                new Intent(MainActivity.this,
                                        AddEditActivity.class);

                        intent.putExtra("mahasiswa", mahasiswa);

                        launcher.launch(intent);
                    }

                    @Override
                    public void onDelete(Mahasiswa mahasiswa) {
                        showDeleteConfirmation(mahasiswa);
                    }
                });

        rvMahasiswa.setLayoutManager(
                new LinearLayoutManager(this));

        rvMahasiswa.setAdapter(adapter);
    }

    private void loadData() {

        showLoading(true);

        Call<List<Mahasiswa>> call =
                apiService.getAllMahasiswa();

        call.enqueue(new Callback<List<Mahasiswa>>() {

            @Override
            public void onResponse(
                    Call<List<Mahasiswa>> call,
                    Response<List<Mahasiswa>> response
            ) {

                showLoading(false);

                swipeRefresh.setRefreshing(false);

                if (response.isSuccessful()
                        && response.body() != null) {

                    List<Mahasiswa> data = response.body();

                    adapter.setData(data);

                    if (data.isEmpty()) {

                        Toast.makeText(
                                MainActivity.this,
                                "Belum ada data mahasiswa",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                } else {

                    Toast.makeText(
                            MainActivity.this,
                            "Gagal memuat data",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<List<Mahasiswa>> call,
                    Throwable t
            ) {

                showLoading(false);

                swipeRefresh.setRefreshing(false);

                Toast.makeText(
                        MainActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void deleteMahasiswa(Mahasiswa mahasiswa) {

        showLoading(true);

        Call<Map<String, String>> call =
                apiService.deleteMahasiswa(mahasiswa);

        call.enqueue(new Callback<Map<String, String>>() {

            @Override
            public void onResponse(
                    Call<Map<String, String>> call,
                    Response<Map<String, String>> response
            ) {

                showLoading(false);

                if (response.isSuccessful()
                        && response.body() != null) {

                    Map<String, String> result =
                            response.body();

                    if (result.containsKey("message")) {

                        Toast.makeText(
                                MainActivity.this,
                                result.get("message"),
                                Toast.LENGTH_SHORT
                        ).show();

                        loadData();

                    } else if (result.containsKey("error")) {

                        Toast.makeText(
                                MainActivity.this,
                                result.get("error"),
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                } else {

                    Toast.makeText(
                            MainActivity.this,
                            "Gagal menghapus data",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<Map<String, String>> call,
                    Throwable t
            ) {

                showLoading(false);

                Toast.makeText(
                        MainActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void showDeleteConfirmation(Mahasiswa mahasiswa) {

        new AlertDialog.Builder(this)
                .setTitle("Hapus Data")
                .setMessage(
                        "Apakah Anda yakin ingin menghapus data "
                                + mahasiswa.getNama() + "?"
                )
                .setPositiveButton(
                        "Hapus",
                        (dialog, which) ->
                                deleteMahasiswa(mahasiswa)
                )
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showLoading(boolean isLoading) {

        progressBar.setVisibility(
                isLoading ? View.VISIBLE : View.GONE
        );
    }
}