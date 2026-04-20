package com.example.navwayjava;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class EmpresaListActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private EmpresaAdapter adapter;
    private RecyclerView rvEmpresas;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_empresa_list);

        db = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        rvEmpresas = findViewById(R.id.rvEmpresas);
        tvEmpty = findViewById(R.id.tvEmpty);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        adapter = new EmpresaAdapter(new ArrayList<>(), new EmpresaAdapter.OnEmpresaClickListener() {
            @Override
            public void onEditClick(Empresa empresa) {
                Intent intent = new Intent(EmpresaListActivity.this, EmpresaFormActivity.class);
                intent.putExtra("EMPRESA_ID", empresa.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Empresa empresa) {
                showDeleteConfirmation(empresa);
            }
        });

        rvEmpresas.setLayoutManager(new LinearLayoutManager(this));
        rvEmpresas.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, EmpresaFormActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            performLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void performLogout() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEmpresas();
    }

    private void loadEmpresas() {
        List<Empresa> empresas = db.getAllEmpresas();
        adapter.updateList(empresas);

        if (empresas.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvEmpresas.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvEmpresas.setVisibility(View.VISIBLE);
        }
    }

    private void showDeleteConfirmation(Empresa empresa) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_excluir_titulo)
                .setMessage(R.string.dialog_excluir_mensagem)
                .setPositiveButton(R.string.dialog_sim, (dialog, which) -> {
                    db.deleteEmpresa(empresa.getId());
                    Toast.makeText(this, R.string.sucesso_excluir, Toast.LENGTH_SHORT).show();
                    loadEmpresas();
                })
                .setNegativeButton(R.string.dialog_nao, null)
                .show();
    }
}
