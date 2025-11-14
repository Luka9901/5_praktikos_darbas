package com.example.a5_praktikos_darbas;

import android.os.Bundle;
import android.os.AsyncTask;

import androidx.appcompat.app.AppCompatActivity;

import android.widget.ArrayAdapter;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;

public class MainActivity extends AppCompatActivity {

    private ListView lvItems;
    private TextView tvStatus;
    private Switch swUseAsync;
    private EditText etFilter;

    private final String API_URL = "https://api.frankfurter.app/latest";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        lvItems = findViewById(R.id.lv_items);
        tvStatus = findViewById(R.id.tv_status);
        swUseAsync = findViewById(R.id.sw_use_async_task);
        etFilter = findViewById(R.id.et_filter);
    }

    public void onBtnGetDataClick(View v) {
        String filter = etFilter.getText().toString().trim().toUpperCase();

        if (swUseAsync.isChecked()) {
            tvStatus.setText("Loading using AsyncTask...");
            new LoadRatesTask(filter).execute();
        } else {
            tvStatus.setText("Loading without AsyncTask...");
            loadWithoutAsync(filter);
        }
    }

    private void loadWithoutAsync(String filter) {
        new Thread(() -> {
            try {
                ArrayList<String> result = fetchData(filter);
                runOnUiThread(() -> updateList(result));
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> tvStatus.setText("Error loading data!"));
            }
        }).start();
    }

    private class LoadRatesTask extends AsyncTask<Void, Void, ArrayList<String>> {

        private final String filterCode;

        LoadRatesTask(String filterCode) {
            this.filterCode = filterCode;
        }

        @Override
        protected ArrayList<String> doInBackground(Void... voids) {
            try {
                return fetchData(filterCode);
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(ArrayList<String> list) {
            updateList(list);
        }
    }

    private ArrayList<String> fetchData(String filter) throws Exception {
        URL url = new URL(API_URL);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();

        InputStream is = con.getInputStream();
        StringBuilder sb = new StringBuilder();
        int ch;
        while ((ch = is.read()) != -1) sb.append((char) ch);

        JSONObject json = new JSONObject(sb.toString());
        JSONObject rates = json.getJSONObject("rates");

        ArrayList<String> list = new ArrayList<>();

        Iterator<String> iterator = rates.keys();
        while (iterator.hasNext()) {
            String key = iterator.next();

            if (filter.isEmpty() || key.equalsIgnoreCase(filter)) {
                String item = key + " = " + rates.getDouble(key);
                list.add(item);
            }
        }
        return list;
    }

    private void updateList(ArrayList<String> list) {
        if (list == null || list.isEmpty()) {
            tvStatus.setText("Nothing found!");
        } else {
            tvStatus.setText("Done!");
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, list);
        lvItems.setAdapter(adapter);
    }
}