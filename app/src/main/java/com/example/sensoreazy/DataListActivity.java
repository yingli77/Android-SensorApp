package com.example.sensoreazy;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class DataListActivity extends AppCompatActivity {
    private SensorDatabaseHelper dbHelper;
    private SensorDataAdapter adapter;
    private List<SensorData> dataList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_list);

        dbHelper = new SensorDatabaseHelper(this);
        RecyclerView rv = findViewById(R.id.recycler_view);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SensorDataAdapter(dataList);
        rv.setAdapter(adapter);

        Button btnAll = findViewById(R.id.btn_all);
        Button btnLight = findViewById(R.id.btn_light);
        Button btnTemp = findViewById(R.id.btn_temp);

        btnAll.setOnClickListener(v -> loadData(null));
        btnLight.setOnClickListener(v -> loadData("light"));
        btnTemp.setOnClickListener(v -> loadData("temperature"));

        loadData(null);
    }

    private void loadData(String type) {
        dataList.clear();
        if (type == null) {
            dataList.addAll(dbHelper.getAll());
        } else {
            dataList.addAll(dbHelper.getByType(type));
        }
        adapter.notifyDataSetChanged();
        if (dataList.isEmpty()) {
            Toast.makeText(this, "暂无数据", Toast.LENGTH_SHORT).show();
        }
    }
}
