package com.gui;

import com.dao.MagazynDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class KontrahenciFrame extends JFrame {
    private MagazynDAO dao;
    private JTable table;
    private DefaultTableModel model;

    public KontrahenciFrame() {
        super("Zarządzanie Kontrahentami");
        this.dao = new MagazynDAO();
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

         
        String[] cols = {"ID", "Nazwa Firmy", "NIP", "Adres"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

         
        JPanel btnPanel = new JPanel();
        JButton addBtn = new JButton("Dodaj Kontrahenta");
        JButton delBtn = new JButton("Usuń Zaznaczonego");
        
        addBtn.setBackground(new Color(144, 238, 144));
        delBtn.setBackground(new Color(255, 150, 150));

        btnPanel.add(addBtn);
        btnPanel.add(delBtn);
        add(btnPanel, BorderLayout.SOUTH);

        
        addBtn.addActionListener(e -> dodajKontrahentaGUI());
        delBtn.addActionListener(e -> usunKontrahentaGUI());

        odswiez();
    }

    private void odswiez() {
        model.setRowCount(0);
        List<String[]> dane = dao.pobierzDaneKontrahentow();
        for (String[] row : dane) model.addRow(row);
    }

    private void dodajKontrahentaGUI() {
        JPanel p = new JPanel(new GridLayout(3, 2));
        JTextField nazwa = new JTextField();
        JTextField nip = new JTextField();
        JTextField adres = new JTextField();

        p.add(new JLabel("Nazwa Firmy:")); p.add(nazwa);
        p.add(new JLabel("NIP:")); p.add(nip);
        p.add(new JLabel("Adres:")); p.add(adres);

        int res = JOptionPane.showConfirmDialog(this, p, "Nowy Kontrahent", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            if (!nazwa.getText().trim().isEmpty()) {
                boolean ok = dao.dodajKontrahenta(nazwa.getText(), nip.getText(), adres.getText());
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Dodano!");
                    odswiez();
                } else {
                    JOptionPane.showMessageDialog(this, "Błąd dodawania.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Nazwa jest wymagana!");
            }
        }
    }

    private void usunKontrahentaGUI() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Wybierz firmę do usunięcia.");
            return;
        }
        int id = Integer.parseInt((String) model.getValueAt(row, 0));
        String nazwa = (String) model.getValueAt(row, 1);

        if (JOptionPane.showConfirmDialog(this, "Usunąć firmę: " + nazwa + "?", "Potwierdź", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                dao.usunKontrahenta(id);
                JOptionPane.showMessageDialog(this, "Usunięto.");
                odswiez();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}