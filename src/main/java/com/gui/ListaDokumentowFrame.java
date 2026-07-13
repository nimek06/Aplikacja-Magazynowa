package com.gui;

import com.dao.MagazynDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ListaDokumentowFrame extends JFrame {
    private MagazynDAO dao;
    private JTable tabela;
    private DefaultTableModel model;

    public ListaDokumentowFrame(String typDokumentu) {
        super("Rejestr: " + typDokumentu);
        this.dao = new MagazynDAO();
        setSize(800, 500);
        setLocationRelativeTo(null);
        String[] cols = {"ID", "Numer", "Data", "Kontrahent", "Wystawił"};
        model = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        tabela = new JTable(model);
        
        List<String[]> doki = dao.pobierzListeDokumentow(typDokumentu);
        for (String[] d : doki) model.addRow(d);

        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = tabela.getSelectedRow();
                    if (row != -1) pokazSzczegoly(Integer.parseInt((String)model.getValueAt(row, 0)));
                }
            }
        });
        add(new JScrollPane(tabela));
    }

    private void pokazSzczegoly(int id) {
        JDialog d = new JDialog(this, "Szczegóły", true); d.setSize(600, 300); d.setLocationRelativeTo(this);
        DefaultTableModel m = new DefaultTableModel(new String[]{"Produkt", "Ilość", "Cena", "Wartość"}, 0);
        for (String[] p : dao.pobierzPozycjeZDokumentu(id)) m.addRow(p);
        d.add(new JScrollPane(new JTable(m))); d.setVisible(true);
    }
}