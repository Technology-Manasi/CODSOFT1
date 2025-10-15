import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import org.json.JSONObject;

public class CurrencyConverterGUI extends JFrame implements ActionListener {

    private JComboBox<String> baseCurrencyBox, targetCurrencyBox;
    private JTextField amountField, resultField;
    private JButton convertButton;

    public CurrencyConverterGUI() {
        setTitle("💱 Currency Converter");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(6, 2, 10, 10));

        // Labels
        add(new JLabel("Select Base Currency:"));
        String[] currencies = {"USD", "INR", "EUR", "GBP", "JPY", "CAD", "AUD"};
        baseCurrencyBox = new JComboBox<>(currencies);
        add(baseCurrencyBox);

        add(new JLabel("Select Target Currency:"));
        targetCurrencyBox = new JComboBox<>(currencies);
        add(targetCurrencyBox);

        add(new JLabel("Enter Amount:"));
        amountField = new JTextField();
        add(amountField);

        add(new JLabel("Converted Amount:"));
        resultField = new JTextField();
        resultField.setEditable(false);
        add(resultField);

        convertButton = new JButton("Convert");
        convertButton.addActionListener(this);
        add(convertButton);

        // Empty label for alignment
        add(new JLabel(""));

        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String base = (String) baseCurrencyBox.getSelectedItem();
        String target = (String) targetCurrencyBox.getSelectedItem();

        try {
            double amount = Double.parseDouble(amountField.getText());

            // Fetch exchange rates
            String apiUrl = "https://api.exchangerate-api.com/v4/latest/" + base;
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            Scanner sc = new Scanner(url.openStream());
            StringBuilder jsonResponse = new StringBuilder();
            while (sc.hasNext()) {
                jsonResponse.append(sc.nextLine());
            }
            sc.close();

            // Parse JSON
            JSONObject obj = new JSONObject(jsonResponse.toString());
            double rate = obj.getJSONObject("rates").getDouble(target);

            double convertedAmount = amount * rate;
            resultField.setText(String.format("%.2f %s", convertedAmount, target));

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Warning: Please enter a valid number for amount!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Warning: Error fetching exchange rate. Check internet or currency code.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CurrencyConverterGUI());
    }
}
