package com.gui;

import com.dao.MagazynDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class LogiSystemoweFrame extends JFrame {
    private MagazynDAO dao;
    private DefaultTableModel model;
    private JTextField dataOdField, dataDoField;

    public LogiSystemoweFrame() {
        super("Logi Systemowe (Audit Log)");
        this.dao = new MagazynDAO();
        setSize(900, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

         
        JPanel top = new JPanel();
        dataOdField = new JTextField(10);
        dataDoField = new JTextField(10);
        JButton filterBtn = new JButton("Filtruj");
        
        top.add(new JLabel("Data od (YYYY-MM-DD):")); top.add(dataOdField);
        top.add(new JLabel("Data do:")); top.add(dataDoField);
        top.add(filterBtn);
        add(top, BorderLayout.NORTH);

        
        String[] cols = {"Data Zmiany", "Produkt", "Stara Ilość", "Nowa Ilość", "Komunikat"};
        model = new DefaultTableModel(cols, 0);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        
        filterBtn.addActionListener(e -> zaladujLogi());
        
         
        zaladujLogi();
    }

    private void zaladujLogi() {
        model.setRowCount(0);
        List<String[]> logi = dao.pobierzLogi(dataOdField.getText(), dataDoField.getText());
        for (String[] l : logi) model.addRow(l);
    }
}