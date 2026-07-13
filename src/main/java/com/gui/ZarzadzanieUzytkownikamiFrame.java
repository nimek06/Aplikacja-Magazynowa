package com.gui;

import com.dao.MagazynDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ZarzadzanieUzytkownikamiFrame extends JFrame {
    private MagazynDAO dao;
    private JTable table;
    private DefaultTableModel model;
    private int zalogowanyId;

    public ZarzadzanieUzytkownikamiFrame(int zalogowanyId) {
        super("Personel");
        this.dao = new MagazynDAO();
        this.zalogowanyId = zalogowanyId;
        
        setSize(700, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        String[] cols = {"ID", "Login", "Rola"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        JButton addBtn = new JButton("Dodaj Nowego");
        JButton delBtn = new JButton("Usuń Wybranego");
        
        addBtn.setBackground(new Color(144, 238, 144));
        delBtn.setBackground(new Color(255, 150, 150));

        btnPanel.add(addBtn);
        btnPanel.add(delBtn);
        add(btnPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> dodajUseraGUI());
        delBtn.addActionListener(e -> usunUseraGUI());

        odswiez();
    }

    private void odswiez() {
        model.setRowCount(0);
        List<String[]> users = dao.pobierzUzytkownikow();
        for (String[] u : users) model.addRow(u);
    }

    private void dodajUseraGUI() {
        JPanel p = new JPanel(new GridLayout(3, 2));
        JTextField l = new JTextField();
        JPasswordField ps = new JPasswordField();
        JComboBox<String> r = new JComboBox<>(new String[]{"USER", "ADMIN"});
        
        p.add(new JLabel("Login:")); p.add(l);
        p.add(new JLabel("Hasło:")); p.add(ps);
        p.add(new JLabel("Rola:")); p.add(r);

        if (JOptionPane.showConfirmDialog(this, p, "Nowy Pracownik", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (l.getText().isEmpty() || new String(ps.getPassword()).isEmpty()) return;
            if (dao.dodajUzytkownika(l.getText(), new String(ps.getPassword()), (String)r.getSelectedItem())) {
                JOptionPane.showMessageDialog(this, "Dodano!");
                odswiez();
            } else {
                JOptionPane.showMessageDialog(this, "Błąd! Login zajęty?");
            }
        }
    }

    private void usunUseraGUI() {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Zaznacz pracownika!"); return; }
        
        int id = Integer.parseInt((String)model.getValueAt(row, 0));
        String login = (String)model.getValueAt(row, 1);

        if (id == zalogowanyId) {
            JOptionPane.showMessageDialog(this, "Nie możesz usunąć samego siebie!", "Błąd", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "Usunąć konto: " + login + "?", "Potwierdź", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                dao.usunUzytkownika(id);
                odswiez();
                JOptionPane.showMessageDialog(this, "Usunięto.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}