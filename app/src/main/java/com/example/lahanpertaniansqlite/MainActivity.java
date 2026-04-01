package com.example.lahanpertaniansqlite;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {



    DatabaseHelper databaseHelper;
    EditText inputTanggal, inputSuhu, inputKelembaban, inputPh;
    Button btnSimpan;
    ListView listView;
    ArrayList<String> dataList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        databaseHelper = new DatabaseHelper(this);
        inputTanggal = findViewById(R.id.input_tanggal);
        inputSuhu = findViewById(R.id.input_suhu);
        inputKelembaban = findViewById(R.id.input_kelembaban);
        inputPh = findViewById(R.id.input_ph);
        btnSimpan = findViewById(R.id.btn_simpan);
        listView = findViewById(R.id.list_data);

        dataList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, dataList);
        listView.setAdapter(adapter);

        // Set tanggal otomatis saat aplikasi dibuka
        setTanggalOtomatis();

        loadData();

        btnSimpan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveData();
            }
        });

    }

    private void setTanggalOtomatis() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String tanggalSekarang = sdf.format(new Date());
        inputTanggal.setText(tanggalSekarang);
    }

    private void saveData() {
        String tanggal = inputTanggal.getText().toString().trim();
        String suhuStr = inputSuhu.getText().toString().trim();
        String kelembabanStr = inputKelembaban.getText().toString().trim();
        String phStr = inputPh.getText().toString().trim();

        if (tanggal.isEmpty() || suhuStr.isEmpty() || kelembabanStr.isEmpty() || phStr.isEmpty()) {
            Toast.makeText(this, "Semua kolom harus diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double suhu = Double.parseDouble(suhuStr);
            double kelembaban = Double.parseDouble(kelembabanStr);
            double ph = Double.parseDouble(phStr);

            boolean insert = databaseHelper.insertData(tanggal, suhu, kelembaban, ph);
            if (insert) {
                Toast.makeText(this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show();
                loadData();
                inputSuhu.setText("");
                inputKelembaban.setText("");
                inputPh.setText("");
                setTanggalOtomatis();
            } else {
                Toast.makeText(this, "Gagal menyimpan data", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Format angka tidak valid!", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadData() {
        Cursor cursor = databaseHelper.getAllData();
        dataList.clear();
        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                String data = "ID: " + cursor.getInt(0) + ", Tanggal: " + cursor.getString(1) +
                        ", Suhu: " + cursor.getDouble(2) + "°C, Kelembaban: " +
                        cursor.getDouble(3) + "%, pH: " + cursor.getDouble(4);
                dataList.add(data);
            }
            cursor.close();
        } else {
            dataList.add("Belum ada data!");
        }
        adapter.notifyDataSetChanged();
    }
}