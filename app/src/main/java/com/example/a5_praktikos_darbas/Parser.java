package com.example.a5_praktikos_darbas;
import android.util.Log;
import com.example.a5_praktikos_darbas.Parser;
import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
public class Parser {
    private static final String TAG = "Parser";
    public static List<CurrencyRate> parseXml(InputStream inputStream) {
        Log.d(TAG, "parseXml called");
        System.out.println("parseXml called");

        List<CurrencyRate> rates = new ArrayList<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(inputStream);
            doc.getDocumentElement().normalize();

            NodeList nodeList = doc.getElementsByTagName("item");
            for (int i = 0; i < nodeList.getLength(); i++) {
                Element element = (Element) nodeList.item(i);
                String code = element.getElementsByTagName("targetCurrency").item(0).getTextContent();
                String rate = element.getElementsByTagName("exchangeRate").item(0).getTextContent();
                rates.add(new CurrencyRate(code, rate));
                Log.d(TAG, "Parsed: " + code + " - " + rate);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing XML: " + e.getMessage());
            System.out.println("Error parsing XML: " + e.getMessage());
        }
        return rates;
    }
}
