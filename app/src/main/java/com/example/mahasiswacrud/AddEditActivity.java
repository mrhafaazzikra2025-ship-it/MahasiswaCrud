package com.example.mahasiswacrud;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.mahasiswacrud.api.ApiService;
import com.example.mahasiswacrud.api.RetrofitClient;
import com.example.mahasiswacrud.model.Mahasiswa;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddEditActivity extends AppCompatActivity {

    private EditText etNim,
            etNama,
            etJurusan,
            etEmail;

    private Button btnSave;

    private ProgressBar progressBar;

    private ApiService apiService;

    private Mahasiswa mahasiswa;

    private boolean isEdit = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_edit);

        etNim = findViewById(R.id.et_nim);
        etNama = findViewById(R.id.et_nama);
        etJurusan = findViewById(R.id.et_jurusan);
        etEmail = findViewById(R.id.et_email);

        btnSave = findViewById(R.id.btn_save);

        progressBar = findViewById(R.id.progress_bar);

        Toolbar toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {

            getSupportActionBar()
                    .setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        apiService =
                RetrofitClient.getClient()
                        .create(ApiService.class);

        mahasiswa =
                (Mahasiswa) getIntent()
                        .getSerializableExtra("mahasiswa");

        if (mahasiswa != null) {

            isEdit = true;

            setTitle("Edit Mahasiswa");

            fillData();

        } else {

            setTitle("Tambah Mahasiswa");

            mahasiswa = new Mahasiswa();
        }

        btnSave.setOnClickListener(v -> {

            if (validateInput()) {

                if (isEdit) {

                    updateMahasiswa();

                } else {

                    createMahasiswa();
                }
            }
        });
    }

    private void fillData() {

        etNim.setText(mahasiswa.getNim());

        etNama.setText(mahasiswa.getNama());

        etJurusan.setText(mahasiswa.getJurusan());

        etEmail.setText(mahasiswa.getEmail());
    }

    private boolean validateInput() {

        if (etNim.getText().toString().trim().isEmpty()) {

            etNim.setError("NIM tidak boleh kosong");

            etNim.requestFocus();

            return false;
        }

        if (etNama.getText().toString().trim().isEmpty()) {

            etNama.setError("Nama tidak boleh kosong");

            etNama.requestFocus();

            return false;
        }

        if (etJurusan.getText().toString().trim().isEmpty()) {

            etJurusan.setError("Jurusan tidak boleh kosong");

            etJurusan.requestFocus();

            return false;
        }

        if (etEmail.getText().toString().trim().isEmpty()) {

            etEmail.setError("Email tidak boleh kosong");

            etEmail.requestFocus();

            return false;
        }

        return true;
    }

    private void createMahasiswa() {

        showLoading(true);

        Mahasiswa newMahasiswa =
                new Mahasiswa(
                        etNim.getText().toString().trim(),
                        etNama.getText().toString().trim(),
                        etJurusan.getText().toString().trim(),
                        etEmail.getText().toString().trim()
                );

        Call<Map<String, String>> call =
                apiService.createMahasiswa(newMahasiswa);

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

                    Toast.makeText(
                            AddEditActivity.this,
                            result.get("message"),
                            Toast.LENGTH_SHORT
                    ).show();

                    setResult(RESULT_OK);

                    finish();
                }
            }

            @Override
            public void onFailure(
                    Call<Map<String, String>> call,
                    Throwable t
            ) {

                showLoading(false);

                Toast.makeText(
                        AddEditActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void updateMahasiswa() {

        showLoading(true);

        mahasiswa.setNim(
                etNim.getText().toString().trim());

        mahasiswa.setNama(
                etNama.getText().toString().trim());

        mahasiswa.setJurusan(
                etJurusan.getText().toString().trim());

        mahasiswa.setEmail(
                etEmail.getText().toString().trim());

        Call<Map<String, String>> call =
                apiService.updateMahasiswa(mahasiswa);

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

                    Toast.makeText(
                            AddEditActivity.this,
                            result.get("message"),
                            Toast.LENGTH_SHORT
                    ).show();

                    setResult(RESULT_OK);

                    finish();
                }
            }

            @Override
            public void onFailure(
                    Call<Map<String, String>> call,
                    Throwable t
            ) {

                showLoading(false);

                Toast.makeText(
                        AddEditActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void showLoading(boolean isLoading) {

        progressBar.setVisibility(
                isLoading ? View.VISIBLE : View.GONE
        );

        btnSave.setEnabled(!isLoading);

        btnSave.setText(
                isLoading ? "Menyimpan..." : "Simpan"
        );
    }
}
