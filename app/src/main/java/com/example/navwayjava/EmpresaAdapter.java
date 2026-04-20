package com.example.navwayjava;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class EmpresaAdapter extends RecyclerView.Adapter<EmpresaAdapter.EmpresaViewHolder> {

    private List<Empresa> empresas;
    private final OnEmpresaClickListener listener;

    public interface OnEmpresaClickListener {
        void onEditClick(Empresa empresa);
        void onDeleteClick(Empresa empresa);
    }

    public EmpresaAdapter(List<Empresa> empresas, OnEmpresaClickListener listener) {
        this.empresas = empresas;
        this.listener = listener;
    }

    public static class EmpresaViewHolder extends RecyclerView.ViewHolder {
        public final TextView tvNome;
        public final TextView tvCnpj;
        public final TextView tvValor;
        public final ImageButton btnEdit;
        public final ImageButton btnDelete;

        public EmpresaViewHolder(View view) {
            super(view);
            tvNome = view.findViewById(R.id.tvNomeEmpresa);
            tvCnpj = view.findViewById(R.id.tvCnpj);
            tvValor = view.findViewById(R.id.tvValorContrato);
            btnEdit = view.findViewById(R.id.btnEdit);
            btnDelete = view.findViewById(R.id.btnDelete);
        }
    }

    @NonNull
    @Override
    public EmpresaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_empresa, parent, false);
        return new EmpresaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmpresaViewHolder holder, int position) {
        Empresa empresa = empresas.get(position);
        holder.tvNome.setText(empresa.getNomeEmpresa());
        holder.tvCnpj.setText("CNPJ: " + empresa.getCnpj());

        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        holder.tvValor.setText(format.format(empresa.getValorContrato()));

        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(empresa));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(empresa));
    }

    @Override
    public int getItemCount() {
        return empresas.size();
    }

    public void updateList(List<Empresa> newList) {
        this.empresas = newList;
        notifyDataSetChanged();
    }
}
