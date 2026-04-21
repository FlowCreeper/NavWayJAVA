package com.example.navwayjava;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EmpresaHomeActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private long empresaId;
    private Empresa empresa;
    private ViagemAdapter adapter;
    private List<Viagem> listaViagens;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_empresa_home);

        db = new DatabaseHelper(this);
        empresaId = getIntent().getLongExtra("EMPRESA_ID", -1);

        if (empresaId == -1) {
            Toast.makeText(this, "Erro ao carregar dados da empresa", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        empresa = db.getEmpresaById(empresaId);

        TextView tvNomeEmpresa = findViewById(R.id.tvNomeEmpresa);
        TextView tvCNPJ = findViewById(R.id.tvCNPJ);
        RecyclerView rvViagens = findViewById(R.id.rvViagens);
        FloatingActionButton fabAddViagem = findViewById(R.id.fabAddViagem);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (empresa != null) {
            tvNomeEmpresa.setText(empresa.getNomeEmpresa());
            tvCNPJ.setText("CNPJ: " + empresa.getCnpj());
        }

        listaViagens = db.getViagensByEmpresa(empresaId);
        adapter = new ViagemAdapter(listaViagens);
        rvViagens.setLayoutManager(new LinearLayoutManager(this));
        rvViagens.setAdapter(adapter);

        fabAddViagem.setOnClickListener(v -> showAddViagemDialog());
    }

    private void showAddViagemDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nova Viagem");

        View viewInflated = LayoutInflater.from(this).inflate(R.layout.dialog_add_viagem, null);
        final EditText etDestino = viewInflated.findViewById(R.id.etDestino);
        final EditText etDistancia = viewInflated.findViewById(R.id.etDistancia);

        builder.setView(viewInflated);

        builder.setPositiveButton("Adicionar", (dialog, which) -> {
            String destino = etDestino.getText().toString();
            String distanciaStr = etDistancia.getText().toString();

            if (destino.isEmpty() || distanciaStr.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
                return;
            }

            double distancia = Double.parseDouble(distanciaStr);
            String dataAtual = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

            Viagem novaViagem = new Viagem(empresaId, destino, dataAtual, distancia);
            db.insertViagem(novaViagem);
            
            refreshList();
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void refreshList() {
        listaViagens = db.getViagensByEmpresa(empresaId);
        adapter.updateList(listaViagens);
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
}
