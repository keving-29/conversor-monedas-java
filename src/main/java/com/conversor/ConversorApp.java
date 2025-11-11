package com.conversor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.DecimalFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.*;

public class ConversorApp {
    private static final Map<String, String> MONEDAS = new LinkedHashMap<>() {{
        put("USD", "Dólar estadounidense");
        put("EUR", "Euro");
        put("GBP", "Libra esterlina");
        put("JPY", "Yen japonés");
        put("CHF", "Franco suizo");
        put("CAD", "Dólar canadiense");
        put("AUD", "Dólar australiano");
        put("CNY", "Yuan chino");
        put("COP", "Peso colombiano");
        put("MXN", "Peso mexicano");
        put("BRL", "Real brasileño");
    }};

    private final RateService service = new RateService();
    private final DecimalFormat format = new DecimalFormat("#,##0.00");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ConversorApp().mostrarGUI());
    }

    private void mostrarGUI() {
        JFrame frame = new JFrame("Conversor de Monedas");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(420, 250);
        frame.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        JTextField cantidadField = new JTextField("1.00");
        JComboBox<String> deBox = new JComboBox<>(MONEDAS.keySet().toArray(new String[0]));
        JComboBox<String> aBox = new JComboBox<>(MONEDAS.keySet().toArray(new String[0]));
        JButton convertirBtn = new JButton("Convertir");
        JButton actualizarBtn = new JButton("Actualizar Tasas");
        JLabel resultadoLbl = new JLabel("Resultado: ");
        JLabel ultimaLbl = new JLabel("Última actualización: (sin datos)");

        c.gridx = 0; c.gridy = 0; frame.add(new JLabel("Cantidad:"), c);
        c.gridx = 1; frame.add(cantidadField, c);

        c.gridx = 0; c.gridy = 1; frame.add(new JLabel("De:"), c);
        c.gridx = 1; frame.add(deBox, c);

        c.gridx = 0; c.gridy = 2; frame.add(new JLabel("A:"), c);
        c.gridx = 1; frame.add(aBox, c);

        c.gridx = 0; c.gridy = 3; frame.add(convertirBtn, c);
        c.gridx = 1; frame.add(actualizarBtn, c);

        c.gridx = 0; c.gridy = 4; c.gridwidth = 2; frame.add(resultadoLbl, c);
        c.gridy = 5; frame.add(ultimaLbl, c);

        frame.setVisible(true);

        ExecutorService executor = Executors.newSingleThreadExecutor();
        actualizarBtn.addActionListener(e -> executor.submit(() -> {
            boolean ok = service.updateRates("USD");
            SwingUtilities.invokeLater(() -> {
                ultimaLbl.setText("Última actualización: " + service.getLastUpdate());
                JOptionPane.showMessageDialog(frame, ok ? "Tasas actualizadas correctamente" : "Error al actualizar tasas");
            });
        }));

        convertirBtn.addActionListener((ActionEvent e) -> {
            try {
                double cantidad = Double.parseDouble(cantidadField.getText().replace(",", "."));
                String de = (String) deBox.getSelectedItem();
                String a = (String) aBox.getSelectedItem();
                double res = service.convert(de, a, cantidad);
                resultadoLbl.setText("Resultado: " + format.format(res) + " " + a);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        });

        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> service.updateRates("USD"), 0, 30, TimeUnit.MINUTES);
    }
}
