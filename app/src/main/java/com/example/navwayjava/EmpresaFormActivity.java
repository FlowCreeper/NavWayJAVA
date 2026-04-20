package com.example.navwayjava;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;

public class EmpresaFormActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private long empresaId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_empresa_form);

        db = new DatabaseHelper(this);
        empresaId = getIntent().getLongExtra("EMPRESA_ID", -1);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        TextInputEditText etCnpj = findViewById(R.id.etCnpj);
        TextInputEditText etNome = findViewById(R.id.etNome);
        TextInputEditText etValor = findViewById(R.id.etValor);
        TextInputEditText etEmail = findViewById(R.id.etEmail);
        TextInputEditText etSenha = findViewById(R.id.etSenha);
        Button btnSalvar = findViewById(R.id.btnSalvar);
        Button btnCancelar = findViewById(R.id.btnCancelar);

        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        if (empresaId != -1) {
            toolbar.setTitle(getString(R.string.titulo_editar));
            Empresa empresa = db.getEmpresaById(empresaId);
            if (empresa != null) {
                etCnpj.setText(empresa.getCnpj());
                etNome.setText(empresa.getNomeEmpresa());
                etValor.setText(String.valueOf(empresa.getValorContrato()));
                etEmail.setText(empresa.getEmail());
                etSenha.setText(empresa.getSenha());
            }
        } else {
            toolbar.setTitle(getString(R.string.titulo_adicionar));
        }

        btnSalvar.setOnClickListener(v -> {
            String cnpj = etCnpj.getText() != null ? etCnpj.getText().toString() : "";
            String nome = etNome.getText() != null ? etNome.getText().toString() : "";
            String valorStr = etValor.getText() != null ? etValor.getText().toString() : "";
            String email = etEmail.getText() != null ? etEmail.getText().toString() : "";
            String senha = etSenha.getText() != null ? etSenha.getText().toString() : "";

            if (cnpj.isEmpty()) {
                etCnpj.setError(getString(R.string.erro_cnpj));
                return;
            }
            if (nome.isEmpty()) {
                etNome.setError(getString(R.string.erro_nome));
                return;
            }
            if (valorStr.isEmpty()) {
                etValor.setError(getString(R.string.erro_valor));
                return;
            }
            if (email.isEmpty()) {
                etEmail.setError(getString(R.string.erro_email));
                return;
            }
            if (senha.isEmpty()) {
                etSenha.setError(getString(R.string.erro_senha));
                return;
            }

            double valor;
            try {
                valor = Double.parseDouble(valorStr);
            } catch (NumberFormatException e) {
                valor = 0.0;
            }

            Empresa empresa = new Empresa(
                    (empresaId != -1) ? empresaId : 0,
                    cnpj,
                    nome,
                    valor,
                    email,
                    senha
            );

            if (empresaId != -1) {
                db.updateEmpresa(empresa);
            } else {
                db.insertEmpresa(empresa);
            }

            Toast.makeText(this, R.string.sucesso_salvar, Toast.LENGTH_SHORT).show();
            finish();
        });

        btnCancelar.setOnClickListener(v -> finish());
    }
}
