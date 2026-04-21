package com.example.navwayjava;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ViagemAdapter extends RecyclerView.Adapter<ViagemAdapter.ViagemViewHolder> {

    private List<Viagem> viagens;

    public ViagemAdapter(List<Viagem> viagens) {
        this.viagens = viagens;
    }

    @NonNull
    @Override
    public ViagemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_viagem, parent, false);
        return new ViagemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViagemViewHolder holder, int position) {
        Viagem viagem = viagens.get(position);
        holder.tvDestino.setText(viagem.getDestino());
        holder.tvData.setText("Data: " + viagem.getDataViagem());
        holder.tvDistancia.setText(String.format("%.2f km", viagem.getDistancia()));
    }

    @Override
    public int getItemCount() {
        return viagens.size();
    }

    public void updateList(List<Viagem> newList) {
        this.viagens = newList;
        notifyDataSetChanged();
    }

    static class ViagemViewHolder extends RecyclerView.ViewHolder {
        TextView tvDestino, tvData, tvDistancia;

        public ViagemViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDestino = itemView.findViewById(R.id.tvDestino);
            tvData = itemView.findViewById(R.id.tvData);
            tvDistancia = itemView.findViewById(R.id.tvDistancia);
        }
    }
}
