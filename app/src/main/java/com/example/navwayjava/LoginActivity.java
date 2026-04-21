package com.example.navwayjava;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);

        TextInputEditText etUsuario = findViewById(R.id.etUsuario);
        TextInputEditText etSenha = findViewById(R.id.etSenha);
        Button btnEntrar = findViewById(R.id.btnEntrar);

        btnEntrar.setOnClickListener(v -> {
            String inputUser = etUsuario.getText() != null ? etUsuario.getText().toString() : "";
            String senha = etSenha.getText() != null ? etSenha.getText().toString() : "";

            if (inputUser.isEmpty() || senha.isEmpty()) {
                Toast.makeText(this, getString(R.string.erro_campos_vazios), Toast.LENGTH_SHORT).show();
                return;
            }

            // 1. Tenta autenticar como Admin (tabela usuarios)
            if (db.authenticateUser(inputUser, senha)) {
                if (db.isAdmin(inputUser)) {
                    Intent intent = new Intent(this, EmpresaListActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Acesso restrito", Toast.LENGTH_SHORT).show();
                }
                return;
            }

            // 2. Tenta autenticar como Empresa (tabela empresas via email)
            if (db.authenticateCompany(inputUser, senha)) {
                Empresa empresa = db.getEmpresaByEmail(inputUser);
                if (empresa != null) {
                    Intent intent = new Intent(this, EmpresaHomeActivity.class);
                    intent.putExtra("EMPRESA_ID", empresa.getId());
                    Toast.makeText(this, "Bem-vindo " + empresa.getNomeEmpresa(), Toast.LENGTH_SHORT).show();
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Erro ao carregar dados da empresa", Toast.LENGTH_SHORT).show();
                }
                return;
            }

            // Se chegou aqui, credenciais são inválidas
            Toast.makeText(this, getString(R.string.erro_login), Toast.LENGTH_SHORT).show();
        });
    }
}
