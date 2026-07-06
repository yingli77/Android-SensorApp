package com.example.sensoreazy;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SensorDataAdapter extends RecyclerView.Adapter<SensorDataAdapter.VH> {
    private final List<SensorData> data;

    public SensorDataAdapter(List<SensorData> data) {
        this.data = data;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sensor_data, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        SensorData d = data.get(position);
        holder.tvTime.setText(d.getTimestamp());
        holder.tvType.setText(typeName(d.getSensorType()));
        holder.tvValue.setText(String.format("%.2f", d.getValue()));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    private String typeName(String type) {
        switch (type) {
            case "light": return "光线";
            case "temperature": return "温度";
            default: return type;
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTime, tvType, tvValue;

        VH(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvType = itemView.findViewById(R.id.tv_type);
            tvValue = itemView.findViewById(R.id.tv_value);
        }
    }
}
