package com.example.a5_praktikos_darbas;

import android.os.AsyncTask;
import android.util.Log;
import com.example.a5_praktikos_darbas.CurrencyRate;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
public class DataLoader extends AsyncTask<String, Void, List<CurrencyRate>> {

    public interface OnDataLoadedListener {
        void onDataLoaded(List<CurrencyRate> rates);
    }

    private OnDataLoadedListener listener;

    public DataLoader(OnDataLoadedListener listener) {
        this.listener = listener;
    }

    @Override
    protected List<CurrencyRate> doInBackground(String... urls) {
        Log.d("DataLoader", "doInBackground called");
        System.out.println("doInBackground called");
        try {
            URL url = new URL(urls[0]);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.connect();
            InputStream inputStream = connection.getInputStream();
            return Parser.parseXml(inputStream);
        } catch (Exception e) {
            Log.e("DataLoader", "Error: " + e.getMessage());
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

    @Override
    protected void onPostExecute(List<CurrencyRate> rates) {
        Log.d("DataLoader", "onPostExecute called");
        System.out.println("onPostExecute called");
        if (listener != null) {
            listener.onDataLoaded(rates);
        }
    }
}
