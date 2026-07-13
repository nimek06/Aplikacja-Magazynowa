package com.gui;

import com.dao.MagazynDAO;
import com.model.Produkt;
import com.model.Uzytkownik;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> columnFilterBox;
    private JTextField filterValueField;
    private JLabel statusLabel;
    
    private MagazynDAO dao;
    private Uzytkownik zalogowanyUzytkownik;

    public MainFrame(Uzytkownik user) {
        super("System Magazynowy ERP - Zalogowano: " + user.getLogin() + " [" + user.getRola() + "]");
        this.zalogowanyUzytkownik = user;
        this.dao = new MagazynDAO();

        this.setSize(1200, 750);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setLayout(new BorderLayout());

        initTopPanel();
        initTablePanel();
        initBottomPanel();

        odswiezTabele();
    }

    public Uzytkownik getZalogowanyUzytkownik() { return zalogowanyUzytkownik; }

    private void initTopPanel() {
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Szukanie"));
        String[] columns = {"Nazwa Produktu", "Kategoria", "Ilość", "Cena Netto"};
        columnFilterBox = new JComboBox<>(columns);
        filterValueField = new JTextField(15);
        JButton searchButton = new JButton("Szukaj");
        JButton clearButton = new JButton("X");
        
        filterPanel.add(new JLabel("Kolumna:")); filterPanel.add(columnFilterBox);
        filterPanel.add(filterValueField); filterPanel.add(searchButton); filterPanel.add(clearButton);

        
        JPanel operacjePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        operacjePanel.setBorder(BorderFactory.createTitledBorder("Magazyn"));
        JButton pzButton = new JButton("NOWE PZ"); pzButton.setBackground(new Color(144, 238, 144));
        JButton wzButton = new JButton("NOWE WZ"); wzButton.setBackground(new Color(255, 150, 150));
        JButton historyButton = new JButton("Historia Partii");
        JButton listPzBtn = new JButton("Rejestr PZ");
        JButton listWzBtn = new JButton("Rejestr WZ");

        operacjePanel.add(pzButton); operacjePanel.add(wzButton);
        operacjePanel.add(new JSeparator(SwingConstants.VERTICAL));
        operacjePanel.add(historyButton); operacjePanel.add(listPzBtn); operacjePanel.add(listWzBtn);

        
        JPanel adminPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        if ("ADMIN".equals(zalogowanyUzytkownik.getRola())) {
            adminPanel.setBorder(BorderFactory.createTitledBorder("Panel Administratora"));
            adminPanel.setBackground(new Color(240, 240, 255));

            JButton addProdButton = new JButton("Dodaj Produkt");
            JButton editProdButton = new JButton("Edytuj");
            JButton delProdButton = new JButton("Usuń");
            JButton valueButton = new JButton("$$ Wartość $$"); valueButton.setBackground(Color.ORANGE);
            
             
            JButton usersButton = new JButton("Zarządzaj Personelem");
            JButton kontrButton = new JButton("Kontrahenci");
            kontrButton.setBackground(new Color(200, 200, 255));
            JButton logsBtn = new JButton("Logi Systemowe");

            adminPanel.add(addProdButton); adminPanel.add(editProdButton); adminPanel.add(delProdButton);
            adminPanel.add(new JSeparator(SwingConstants.VERTICAL));
            adminPanel.add(kontrButton); adminPanel.add(usersButton); adminPanel.add(valueButton); adminPanel.add(logsBtn);

            addProdButton.addActionListener(e -> dodajProduktGUI());
            editProdButton.addActionListener(e -> edytujProduktGUI());
            delProdButton.addActionListener(e -> usunProduktGUI());
            valueButton.addActionListener(e -> JOptionPane.showMessageDialog(this, String.format("Wartość (FIFO): %.2f PLN", dao.obliczWartoscMagazynu())));
            
            
            usersButton.addActionListener(e -> new ZarzadzanieUzytkownikamiFrame(zalogowanyUzytkownik.getId()).setVisible(true));
            
            kontrButton.addActionListener(e -> new KontrahenciFrame().setVisible(true));
            logsBtn.addActionListener(e -> new LogiSystemoweFrame().setVisible(true));
        }

        searchButton.addActionListener(e -> wykonajFiltrowanie());
        filterValueField.addActionListener(e -> wykonajFiltrowanie());
        clearButton.addActionListener(e -> { filterValueField.setText(""); odswiezTabele(); });
        
        pzButton.addActionListener(e -> new NowyDokumentFrame(this, "PZ").setVisible(true));
        wzButton.addActionListener(e -> new NowyDokumentFrame(this, "WZ").setVisible(true));
        historyButton.addActionListener(e -> pokazHistorie());
        listPzBtn.addActionListener(e -> new ListaDokumentowFrame("PZ").setVisible(true));
        listWzBtn.addActionListener(e -> new ListaDokumentowFrame("WZ").setVisible(true));

        topPanel.add(filterPanel);
        topPanel.add(operacjePanel);
        if (adminPanel.getComponentCount() > 0) topPanel.add(adminPanel);

        this.add(topPanel, BorderLayout.NORTH);
    }

    private void initTablePanel() {
        String[] columns = {"ID", "Nazwa Produktu", "Kategoria", "Ilość", "Cena Netto"};
        tableModel = new DefaultTableModel(columns, 0) { @Override public boolean isCellEditable(int row, int column) { return false; } };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        this.add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void initBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusLabel = new JLabel("Gotowy");
        panel.add(statusLabel);
        this.add(panel, BorderLayout.SOUTH);
    }

    public void odswiezTabele() {
        List<Produkt> wszystkie = dao.pobierzWszystkieProdukty();
        zaladujDane(wszystkie);
        statusLabel.setText("Produkty: " + wszystkie.size());
    }

    private void wykonajFiltrowanie() {
        String col = (String) columnFilterBox.getSelectedItem();
        String txt = filterValueField.getText().trim();
        if (txt.isEmpty()) { odswiezTabele(); return; }
        String op = "LIKE", val = txt;
        if (txt.startsWith(">=")) { op = ">="; val = txt.substring(2); }
        else if (txt.startsWith("<=")) { op = "<="; val = txt.substring(2); }
        else if (txt.startsWith(">")) { op = ">"; val = txt.substring(1); }
        else if (txt.startsWith("<")) { op = "<"; val = txt.substring(1); }
        else if (txt.startsWith("=")) { op = "="; val = txt.substring(1); }
        zaladujDane(dao.filtrujDynamicznie(col, op, val));
    }

    private void zaladujDane(List<Produkt> produkty) {
        tableModel.setRowCount(0);
        for (Produkt p : produkty) tableModel.addRow(new Object[]{p.getId(), p.getNazwa(), p.getKategoria(), p.getStanMagazynowy(), p.getCena()});
    }

    private void dodajProduktGUI() {
        JPanel panel = new JPanel(new GridLayout(3, 2));
        JTextField nazwaField = new JTextField();
        JTextField cenaField = new JTextField();
        JComboBox<String> katBox = new JComboBox<>(dao.pobierzNazwyKategorii().toArray(new String[0]));
        katBox.setEditable(true);
        panel.add(new JLabel("Nazwa:")); panel.add(nazwaField);
        panel.add(new JLabel("Kategoria:")); panel.add(katBox);
        panel.add(new JLabel("Cena Netto:")); panel.add(cenaField);
        if (JOptionPane.showConfirmDialog(null, panel, "Nowy Produkt", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try { if(dao.dodajProdukt(nazwaField.getText(), (String)katBox.getSelectedItem(), Double.parseDouble(cenaField.getText()))) odswiezTabele(); } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Błąd danych!"); }
        }
    }

    private void edytujProduktGUI() {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Zaznacz produkt!"); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        JPanel panel = new JPanel(new GridLayout(3, 2));
        JTextField nazwaField = new JTextField((String)tableModel.getValueAt(row, 1));
        JTextField cenaField = new JTextField();
        JComboBox<String> katBox = new JComboBox<>(dao.pobierzNazwyKategorii().toArray(new String[0]));
        katBox.setSelectedItem(tableModel.getValueAt(row, 2));
        katBox.setEditable(true);
        panel.add(new JLabel("Nowa Nazwa:")); panel.add(nazwaField);
        panel.add(new JLabel("Nowa Kategoria:")); panel.add(katBox);
        panel.add(new JLabel("Nowa Cena:")); panel.add(cenaField);
        if (JOptionPane.showConfirmDialog(null, panel, "Edycja", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try { if(dao.edytujProdukt(id, nazwaField.getText(), (String)katBox.getSelectedItem(), Double.parseDouble(cenaField.getText()))) odswiezTabele(); } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Błąd!"); }
        }
    }

    private void usunProduktGUI() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        if (JOptionPane.showConfirmDialog(this, "Usunąć?", "Potwierdź", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try { dao.usunProdukt((int)tableModel.getValueAt(row, 0)); odswiezTabele(); } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        }
    }

    private void pokazHistorie() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        List<String[]> historia = dao.pobierzHistorieDostaw((int)tableModel.getValueAt(row, 0));
        JDialog d = new JDialog(this, "Historia", true); d.setSize(600, 300); d.setLocationRelativeTo(this);
        DefaultTableModel m = new DefaultTableModel(new String[]{"Dok", "Data", "Stan", "Cena"}, 0);
        for(String[] s : historia) m.addRow(s);
        d.add(new JScrollPane(new JTable(m))); d.setVisible(true);
    }
}