package com.gui;

import com.dao.MagazynDAO;
import com.model.KoszykPozycja;
import com.model.Produkt;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class NowyDokumentFrame extends JFrame {

    private String typDokumentu; 
    private MagazynDAO dao;
    private List<KoszykPozycja> koszyk;
    private MainFrame rodzic;

    
    private JTable tabelaProduktow;
    private JTable tabelaKoszyka;
    private DefaultTableModel modelKoszyka;
    private DefaultTableModel modelProd; 
    private JLabel sumaLabel;
    private JComboBox<String> kontrahentBox;

    
    private JComboBox<String> columnFilterBox;
    private JTextField filterValueField;

    public NowyDokumentFrame(MainFrame rodzic, String typ) {
        super("Nowy Dokument: " + typ);
        this.rodzic = rodzic;
        this.typDokumentu = typ;
        this.dao = new MagazynDAO();
        this.koszyk = new ArrayList<>();

        this.setSize(1200, 700);  
        this.setLocationRelativeTo(null);
        this.setLayout(new GridLayout(1, 2));  

         
        JPanel lewyPanel = new JPanel(new BorderLayout());
        lewyPanel.setBorder(BorderFactory.createTitledBorder("1. Wybierz Produkt z Katalogu"));

         
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBackground(new Color(245, 245, 245));
        
        String[] columns = {"Nazwa Produktu", "Kategoria", "Ilość", "Cena Netto"};
        columnFilterBox = new JComboBox<>(columns);
        filterValueField = new JTextField(12);
        JButton searchButton = new JButton("Szukaj");
        JButton clearButton = new JButton("X");
        
        filterPanel.add(new JLabel("Filtr:"));
        filterPanel.add(columnFilterBox);
        filterPanel.add(filterValueField);
        filterPanel.add(searchButton);
        filterPanel.add(clearButton);

        lewyPanel.add(filterPanel, BorderLayout.NORTH);  

        
        String[] kolumnyProd = {"ID", "Nazwa", "Kategoria", "Stan", "Cena Bazowa"};
        modelProd = new DefaultTableModel(kolumnyProd, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        
        tabelaProduktow = new JTable(modelProd);
         
        tabelaProduktow.getColumnModel().getColumn(0).setPreferredWidth(30);
        
        lewyPanel.add(new JScrollPane(tabelaProduktow), BorderLayout.CENTER);

         
        odswiezTabeleProduktow(dao.pobierzWszystkieProdukty());

         
        JPanel panelDodawania = new JPanel(new GridLayout(4, 2, 5, 5));
        JTextField iloscField = new JTextField();
        JTextField cenaField = new JTextField();
        JButton dodajBtn = new JButton("DODAJ DO DOKUMENTU >>");
        
        List<String> kontr = dao.pobierzListęKontrahentow();
        kontrahentBox = new JComboBox<>(kontr.toArray(new String[0]));

        panelDodawania.add(new JLabel("Kontrahent:"));
        panelDodawania.add(kontrahentBox);
        panelDodawania.add(new JLabel("Ilość:"));
        panelDodawania.add(iloscField);
        panelDodawania.add(new JLabel(typ.equals("PZ") ? "Cena Zakupu:" : "Cena Sprzedaży:"));
        panelDodawania.add(cenaField);
        panelDodawania.add(new JLabel(""));  
        panelDodawania.add(dodajBtn);

        lewyPanel.add(panelDodawania, BorderLayout.SOUTH);

         
        JPanel prawyPanel = new JPanel(new BorderLayout());
        prawyPanel.setBorder(BorderFactory.createTitledBorder("2. Pozycje Dokumentu (" + typ + ")"));

        String[] kolumnyKoszyk = {"Nazwa", "Ilość", "Cena", "Wartość"};
        modelKoszyka = new DefaultTableModel(kolumnyKoszyk, 0);
        tabelaKoszyka = new JTable(modelKoszyka);
        
        prawyPanel.add(new JScrollPane(tabelaKoszyka), BorderLayout.CENTER);

        JPanel stopkaPanel = new JPanel(new BorderLayout());
        sumaLabel = new JLabel("Suma: 0.00 PLN");
        sumaLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        JButton zapiszBtn = new JButton("ZATWIERDŹ I ZAPISZ");
        zapiszBtn.setBackground(new Color(144, 238, 144));
        zapiszBtn.setPreferredSize(new Dimension(200, 50));

        stopkaPanel.add(sumaLabel, BorderLayout.WEST);
        stopkaPanel.add(zapiszBtn, BorderLayout.EAST);
        prawyPanel.add(stopkaPanel, BorderLayout.SOUTH);

       

         
        searchButton.addActionListener(e -> wykonajFiltrowanie());
        clearButton.addActionListener(e -> {
            filterValueField.setText("");
            odswiezTabeleProduktow(dao.pobierzWszystkieProdukty());
        });
        
        filterValueField.addActionListener(e -> wykonajFiltrowanie());

        
        dodajBtn.addActionListener(e -> {
            int row = tabelaProduktow.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Wybierz produkt z lewej tabeli!");
                return;
            }
            
            int id = (int) tabelaProduktow.getValueAt(row, 0);
            List<Produkt> znalezione = dao.filtrujDynamicznie("ID", "=", String.valueOf(id));
            if (znalezione.isEmpty()) return;
            Produkt wybranyProdukt = znalezione.get(0);

            try {
                int ilosc = Integer.parseInt(iloscField.getText());
                double cena = Double.parseDouble(cenaField.getText());

                if (ilosc <= 0 || cena < 0) throw new NumberFormatException();

                 
                koszyk.add(new KoszykPozycja(wybranyProdukt, ilosc, cena));
                
                odswiezKoszyk();
                
                iloscField.setText("");
                cenaField.setText("");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Błędna ilość lub cena!");
            }
        });

         
        zapiszBtn.addActionListener(e -> {
            if (koszyk.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Koszyk jest pusty!");
                return;
            }
            
            int idUsera = rodzic.getZalogowanyUzytkownik().getId();
            
            
            String selectedK = (String) kontrahentBox.getSelectedItem();
            int idKontrahenta = 1; 
            if (selectedK != null) {
                try {
                    idKontrahenta = Integer.parseInt(selectedK.split(":")[0]);
                } catch (Exception ex) {}
            }

            try {
                if (typ.equals("PZ")) {
                    dao.zapiszDokumentPZ(koszyk, idUsera, idKontrahenta);
                } else {
                    dao.zapiszDokumentWZ_FIFO(koszyk, idUsera, idKontrahenta);
                }

                JOptionPane.showMessageDialog(this, "Sukces! Dokument zapisany.");
                rodzic.odswiezTabele();  
                this.dispose();  

            } catch (java.sql.SQLException ex) {
                JOptionPane.showMessageDialog(this, 
                    "Błąd zapisu: " + ex.getMessage(), 
                    "Błąd Bazy Danych", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        this.add(lewyPanel);
        this.add(prawyPanel);
    }

     

    private void odswiezTabeleProduktow(List<Produkt> produkty) {
        modelProd.setRowCount(0);
        for (Produkt p : produkty) {
            modelProd.addRow(new Object[]{
                p.getId(), 
                p.getNazwa(), 
                p.getKategoria(), 
                p.getStanMagazynowy(), 
                p.getCena()
            });
        }
    }

    private void wykonajFiltrowanie() {
        String col = (String) columnFilterBox.getSelectedItem();
        String txt = filterValueField.getText().trim();

        if (txt.isEmpty()) {
            odswiezTabeleProduktow(dao.pobierzWszystkieProdukty());
            return;
        }

        String op = "LIKE", val = txt;
        if (txt.startsWith(">=")) { op = ">="; val = txt.substring(2); }
        else if (txt.startsWith("<=")) { op = "<="; val = txt.substring(2); }
        else if (txt.startsWith(">")) { op = ">"; val = txt.substring(1); }
        else if (txt.startsWith("<")) { op = "<"; val = txt.substring(1); }
        else if (txt.startsWith("=")) { op = "="; val = txt.substring(1); }

        List<Produkt> wyniki = dao.filtrujDynamicznie(col, op, val);
        odswiezTabeleProduktow(wyniki);
    }

    private void odswiezKoszyk() {
        modelKoszyka.setRowCount(0);
        double suma = 0;
        for (KoszykPozycja poz : koszyk) {
            modelKoszyka.addRow(new Object[]{
                poz.getProdukt().getNazwa(),
                poz.getIlosc(),
                poz.getCena(),
                poz.getWartosc()
            });
            suma += poz.getWartosc();
        }
        sumaLabel.setText("Suma: " + String.format("%.2f", suma) + " PLN");
    }
}