package com.example.navwayjava;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "empresa_manager.db";
    private static final int DATABASE_VERSION = 2;

    // Tabela Usuarios
    private static final String TABLE_USUARIOS = "usuarios";
    private static final String COL_USER_ID = "id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";
    private static final String COL_IS_ADMIN = "is_admin";

    // Tabela Empresas
    private static final String TABLE_EMPRESAS = "empresas";
    private static final String COL_EMPRESA_ID = "id";
    private static final String COL_CNPJ = "cnpj";
    private static final String COL_NOME_EMPRESA = "nome_empresa";
    private static final String COL_VALOR_CONTRATO = "valor_contrato";
    private static final String COL_EMAIL = "email";
    private static final String COL_SENHA = "senha";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsuarios = "CREATE TABLE " + TABLE_USUARIOS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT NOT NULL UNIQUE, " +
                COL_PASSWORD + " TEXT NOT NULL, " +
                COL_IS_ADMIN + " INTEGER NOT NULL DEFAULT 0)";

        String createEmpresas = "CREATE TABLE " + TABLE_EMPRESAS + " (" +
                COL_EMPRESA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CNPJ + " TEXT NOT NULL, " +
                COL_NOME_EMPRESA + " TEXT NOT NULL, " +
                COL_VALOR_CONTRATO + " REAL NOT NULL, " +
                COL_EMAIL + " TEXT, " +
                COL_SENHA + " TEXT)";

        db.execSQL(createUsuarios);
        db.execSQL(createEmpresas);

        // Inserir usuário admin padrão
        ContentValues adminValues = new ContentValues();
        adminValues.put(COL_USERNAME, "admin");
        adminValues.put(COL_PASSWORD, "admin123");
        adminValues.put(COL_IS_ADMIN, 1);
        db.insert(TABLE_USUARIOS, null, adminValues);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_EMPRESAS + " ADD COLUMN " + COL_EMAIL + " TEXT");
                db.execSQL("ALTER TABLE " + TABLE_EMPRESAS + " ADD COLUMN " + COL_SENHA + " TEXT");
            } catch (Exception e) {
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_USUARIOS);
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_EMPRESAS);
                onCreate(db);
            }
        }
    }

    // ==================== AUTENTICAÇÃO ====================

    public boolean authenticateUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_USUARIOS,
                new String[]{COL_USER_ID},
                COL_USERNAME + " = ? AND " + COL_PASSWORD + " = ?",
                new String[]{username, password},
                null, null, null
        );
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean isAdmin(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_USUARIOS,
                new String[]{COL_IS_ADMIN},
                COL_USERNAME + " = ?",
                new String[]{username},
                null, null, null
        );
        boolean admin = false;
        if (cursor.moveToFirst()) {
            admin = cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_ADMIN)) == 1;
        }
        cursor.close();
        return admin;
    }

    public boolean authenticateCompany(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_EMPRESAS,
                new String[]{COL_EMPRESA_ID},
                COL_EMAIL + " = ? AND " + COL_SENHA + " = ?",
                new String[]{email, password},
                null, null, null
        );
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // ==================== CRUD EMPRESAS ====================

    public long insertEmpresa(Empresa empresa) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CNPJ, empresa.getCnpj());
        values.put(COL_NOME_EMPRESA, empresa.getNomeEmpresa());
        values.put(COL_VALOR_CONTRATO, empresa.getValorContrato());
        values.put(COL_EMAIL, empresa.getEmail());
        values.put(COL_SENHA, empresa.getSenha());
        return db.insert(TABLE_EMPRESAS, null, values);
    }

    public List<Empresa> getAllEmpresas() {
        List<Empresa> empresas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_EMPRESAS,
                null, null, null, null, null,
                COL_NOME_EMPRESA + " ASC"
        );

        while (cursor.moveToNext()) {
            int emailIdx = cursor.getColumnIndex(COL_EMAIL);
            int senhaIdx = cursor.getColumnIndex(COL_SENHA);

            Empresa empresa = new Empresa(
                    cursor.getLong(cursor.getColumnIndexOrThrow(COL_EMPRESA_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_CNPJ)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_NOME_EMPRESA)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_VALOR_CONTRATO)),
                    (emailIdx != -1) ? cursor.getString(emailIdx) : "",
                    (senhaIdx != -1) ? cursor.getString(senhaIdx) : ""
            );
            empresas.add(empresa);
        }
        cursor.close();
        return empresas;
    }

    public Empresa getEmpresaById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_EMPRESAS,
                null,
                COL_EMPRESA_ID + " = ?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        Empresa empresa = null;
        if (cursor.moveToFirst()) {
            int emailIdx = cursor.getColumnIndex(COL_EMAIL);
            int senhaIdx = cursor.getColumnIndex(COL_SENHA);

            empresa = new Empresa(
                    cursor.getLong(cursor.getColumnIndexOrThrow(COL_EMPRESA_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_CNPJ)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_NOME_EMPRESA)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_VALOR_CONTRATO)),
                    (emailIdx != -1) ? cursor.getString(emailIdx) : "",
                    (senhaIdx != -1) ? cursor.getString(senhaIdx) : ""
            );
        }
        cursor.close();
        return empresa;
    }

    public int updateEmpresa(Empresa empresa) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CNPJ, empresa.getCnpj());
        values.put(COL_NOME_EMPRESA, empresa.getNomeEmpresa());
        values.put(COL_VALOR_CONTRATO, empresa.getValorContrato());
        values.put(COL_EMAIL, empresa.getEmail());
        values.put(COL_SENHA, empresa.getSenha());
        return db.update(
                TABLE_EMPRESAS,
                values,
                COL_EMPRESA_ID + " = ?",
                new String[]{String.valueOf(empresa.getId())}
        );
    }

    public int deleteEmpresa(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(
                TABLE_EMPRESAS,
                COL_EMPRESA_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }
}
