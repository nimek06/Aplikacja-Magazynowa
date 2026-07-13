package com.dao;

import com.db.DatabaseConnection;
import com.model.KoszykPozycja;
import com.model.Produkt;
import com.model.Uzytkownik;
import at.favre.lib.crypto.bcrypt.BCrypt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MagazynDAO {

    public List<Produkt> pobierzWszystkieProdukty() {
        List<Produkt> lista = new ArrayList<>();
        String sql = "SELECT * FROM v_produkty_full";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapujProdukt(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Produkt> filtrujDynamicznie(String kolumna, String operator, String wartosc) {
        List<Produkt> lista = new ArrayList<>();
        String kolumnaDB = "nazwa";
        switch (kolumna) {
            case "Nazwa Produktu":
                kolumnaDB = "nazwa";
                break;
            case "Kategoria":
                kolumnaDB = "kategoria";
                break;
            case "Ilość":
                kolumnaDB = "stan_magazynowy";
                break;
            case "Cena Netto":
                kolumnaDB = "cena_netto";
                break;
            case "ID":
                kolumnaDB = "id";
                break;
        }
        String sql = "SELECT * FROM v_produkty_full WHERE " + kolumnaDB + " " + operator + " ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (operator.equals("LIKE")) {
                stmt.setString(1, "%" + wartosc + "%");
            } else {
                try {
                    if (kolumna.equals("Cena Netto")) {
                        stmt.setDouble(1, Double.parseDouble(wartosc));
                    } else {
                        stmt.setInt(1, Integer.parseInt(wartosc));
                    }
                } catch (NumberFormatException e) {
                    stmt.setInt(1, 0);
                }
            }
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                lista.add(mapujProdukt(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public boolean dodajProdukt(String nazwa, String nazwaKategorii, double cena) {
        String sql = "{CALL p_dodaj_nowy_produkt(?, ?, ?)}";
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setString(1, nazwa);
            stmt.setString(2, nazwaKategorii);
            stmt.setDouble(3, cena);
            stmt.execute();

            if (!conn.getAutoCommit()) {
                conn.commit();
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            try {
                DatabaseConnection.getConnection().rollback();
            } catch (SQLException ex) {
            }
            return false;
        }
    }

    public boolean edytujProdukt(int id, String nowaNazwa, String nowaKategoria, double nowaCena) {
        String sql = "{CALL p_edytuj_produkt(?, ?, ?, ?)}";
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setInt(1, id);
            stmt.setString(2, nowaNazwa);
            stmt.setString(3, nowaKategoria);
            stmt.setDouble(4, nowaCena);
            stmt.execute();

            if (!conn.getAutoCommit()) {
                conn.commit();
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            try {
                DatabaseConnection.getConnection().rollback();
            } catch (SQLException ex) {
            }
            return false;
        }
    }

    public void usunProdukt(int id) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM produkty WHERE id = ?")) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            if (e.getMessage().contains("BŁĄD:")) {
                throw e;
            } else {
                throw new SQLException("Produkt jest używany w dokumentach (historia PZ/WZ)!");
            }
        }
    }

    public double obliczWartoscMagazynu() {
        String sql = "SELECT f_oblicz_wartosc_magazynu()";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public List<String[]> pobierzListeDokumentow(String typ) {
        List<String[]> doki = new ArrayList<>();
        String sql = "SELECT id, numer_dokumentu, data_utworzenia, kontrahent, wystawil FROM v_dokumenty_rejestr WHERE typ = ? ORDER BY data_utworzenia DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, typ);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                doki.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("numer_dokumentu"),
                        rs.getString("data_utworzenia"),
                        rs.getString("kontrahent"),
                        rs.getString("wystawil")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return doki;
    }

    public List<String[]> pobierzLogi(String dataOd, String dataDo) {
        List<String[]> logi = new ArrayList<>();
        String sql = "SELECT data_zmiany, produkt, stara_ilosc, nowa_ilosc, komunikat FROM v_logi_czytelne WHERE 1=1";

        if (dataOd != null && !dataOd.isEmpty()) {
            sql += " AND data_zmiany >= ?";
        }
        if (dataDo != null && !dataDo.isEmpty()) {
            sql += " AND data_zmiany <= ?";
        }
        sql += " ORDER BY data_zmiany DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            int index = 1;
            if (dataOd != null && !dataOd.isEmpty()) {
                stmt.setString(index++, dataOd + " 00:00:00");
            }
            if (dataDo != null && !dataDo.isEmpty()) {
                stmt.setString(index++, dataDo + " 23:59:59");
            }
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                logi.add(new String[]{
                        rs.getString("data_zmiany"),
                        rs.getString("produkt"),
                        String.valueOf(rs.getInt("stara_ilosc")),
                        String.valueOf(rs.getInt("nowa_ilosc")),
                        rs.getString("komunikat")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logi;
    }

    public boolean dodajUzytkownika(String login, String hasloJawne, String rola) {
        String hash = BCrypt.withDefaults().hashToString(12, hasloJawne.toCharArray());
        String sql = "{CALL p_dodaj_uzytkownika(?, ?, ?)}";
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setString(1, login);
            stmt.setString(2, hash);
            stmt.setString(3, rola);
            stmt.execute();

            if (!conn.getAutoCommit()) {
                conn.commit();
            }
            return true;
        } catch (SQLException e) {
            try {
                DatabaseConnection.getConnection().rollback();
            } catch (SQLException ex) {
            }
            return false;
        }
    }

    public void usunUzytkownika(int id) throws SQLException {
        String sql = "{CALL p_usun_uzytkownika(?)}";
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setInt(1, id);
            stmt.execute();

            if (!conn.getAutoCommit()) {
                conn.commit();
            }
        } catch (SQLException e) {
            try {
                DatabaseConnection.getConnection().rollback();
            } catch (Exception ex) {
            }
            throw new SQLException("Nie można usunąć użytkownika! (Prawdopodobnie wystawił dokumenty)");
        }
    }

    public boolean dodajKontrahenta(String nazwa, String nip, String adres) {
        String sql = "{CALL p_dodaj_kontrahenta(?, ?, ?)}";
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setString(1, nazwa);
            stmt.setString(2, nip);
            stmt.setString(3, adres);
            stmt.execute();

            if (!conn.getAutoCommit()) {
                conn.commit();
            }
            return true;
        } catch (SQLException e) {
            try {
                DatabaseConnection.getConnection().rollback();
            } catch (SQLException ex) {
            }
            return false;
        }
    }

    public void usunKontrahenta(int id) throws SQLException {
        String sql = "{CALL p_usun_kontrahenta(?)}";
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setInt(1, id);
            stmt.execute();

            if (!conn.getAutoCommit()) {
                conn.commit();
            }
        } catch (SQLException e) {
            try {
                DatabaseConnection.getConnection().rollback();
            } catch (Exception ex) {
            }
            if (e.getMessage().contains("BŁĄD:")) {
                throw e;
            } else {
                throw new SQLException("Nie można usunąć kontrahenta!");
            }
        }
    }

    public Uzytkownik zaloguj(String login, String hasloJawne) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT id, haslo, rola FROM uzytkownicy WHERE login = ?")) {
            stmt.setString(1, login);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                if (BCrypt.verifyer().verify(hasloJawne.toCharArray(), rs.getString("haslo")).verified) {
                    return new Uzytkownik(rs.getInt("id"), login, rs.getString("rola"));
                }
            }
        } catch (SQLException e) {
        }
        return null;
    }

    public List<String[]> pobierzUzytkownikow() {
        List<String[]> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, login, rola FROM uzytkownicy")) {
            while (rs.next()) {
                lista.add(new String[]{
                        String.valueOf(rs.getInt(1)),
                        rs.getString(2),
                        rs.getString(3)
                });
            }
        } catch (Exception e) {
        }
        return lista;
    }

    public List<String[]> pobierzDaneKontrahentow() {
        List<String[]> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, nazwa, nip, adres FROM kontrahenci")) {
            while (rs.next()) {
                lista.add(new String[]{
                        String.valueOf(rs.getInt(1)),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4)
                });
            }
        } catch (Exception e) {
        }
        return lista;
    }

    public List<String> pobierzListęKontrahentow() {
        List<String> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, nazwa FROM kontrahenci")) {
            while (rs.next()) {
                lista.add(rs.getInt(1) + ": " + rs.getString(2));
            }
        } catch (Exception e) {
        }
        return lista;
    }

    public List<String> pobierzNazwyKategorii() {
        List<String> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT nazwa FROM kategorie")) {
            while (rs.next()) {
                lista.add(rs.getString(1));
            }
        } catch (Exception e) {
        }
        return lista;
    }

    public List<String[]> pobierzPozycjeZDokumentu(int id) {
        List<String[]> pozycje = new ArrayList<>();
        String sql = "SELECT p.nazwa, pd.ilosc, pd.cena_jednostkowa FROM pozycje_dokumentu pd JOIN produkty p ON pd.id_produktu=p.id WHERE pd.id_dokumentu=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                pozycje.add(new String[]{
                        rs.getString(1),
                        rs.getString(2),
                        rs.getString(3),
                        String.format("%.2f", rs.getDouble(2) * rs.getDouble(3))
                });
            }
        } catch (Exception e) {
        }
        return pozycje;
    }

    public List<String[]> pobierzHistorieDostaw(int id) {
        List<String[]> historia = new ArrayList<>();
        String sql = "SELECT d.numer_dokumentu, d.data_utworzenia, pd.ilosc, pd.ilosc_pozostala, pd.cena_jednostkowa FROM pozycje_dokumentu pd JOIN dokumenty d ON pd.id_dokumentu = d.id WHERE pd.id_produktu = ? AND d.typ = 'PZ' ORDER BY d.data_utworzenia DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                historia.add(new String[]{
                        rs.getString("numer_dokumentu"),
                        rs.getString("data_utworzenia"),
                        rs.getInt("ilosc") + "/" + rs.getInt("ilosc_pozostala"),
                        rs.getString("cena_jednostkowa")
                });
            }
        } catch (SQLException e) {
        }
        return historia;
    }

    public void zapiszDokumentPZ(List<KoszykPozycja> koszyk, int idUsera, int idKontrahenta) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String sqlDok = "INSERT INTO dokumenty (numer_dokumentu, typ, id_kontrahenta, id_uzytkownika) VALUES (?, 'PZ', ?, ?)";
            PreparedStatement stmtDok = conn.prepareStatement(sqlDok, Statement.RETURN_GENERATED_KEYS);
            stmtDok.setString(1, "PZ/" + System.currentTimeMillis());
            stmtDok.setInt(2, idKontrahenta);
            stmtDok.setInt(3, idUsera);
            stmtDok.executeUpdate();

            ResultSet rs = stmtDok.getGeneratedKeys();
            int idDok = 0;
            if (rs.next()) {
                idDok = rs.getInt(1);
            }

            String sqlPoz = "INSERT INTO pozycje_dokumentu (id_dokumentu, id_produktu, ilosc, ilosc_pozostala, cena_jednostkowa) VALUES (?, ?, ?, ?, ?)";
            String sqlUpd = "UPDATE produkty SET stan_magazynowy = stan_magazynowy + ? WHERE id = ?";

            PreparedStatement stmtPoz = conn.prepareStatement(sqlPoz);
            PreparedStatement stmtProd = conn.prepareStatement(sqlUpd);

            for (KoszykPozycja poz : koszyk) {
                stmtPoz.setInt(1, idDok);
                stmtPoz.setInt(2, poz.getProdukt().getId());
                stmtPoz.setInt(3, poz.getIlosc());
                stmtPoz.setInt(4, poz.getIlosc());
                stmtPoz.setBigDecimal(5, poz.getCena());
                stmtPoz.executeUpdate();

                stmtProd.setInt(1, poz.getIlosc());
                stmtProd.setInt(2, poz.getProdukt().getId());
                stmtProd.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
            }
            throw e;
        }
    }

    public void zapiszDokumentWZ_FIFO(List<KoszykPozycja> koszyk, int idUsera, int idKontrahenta) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String sqlDok = "INSERT INTO dokumenty (numer_dokumentu, typ, id_kontrahenta, id_uzytkownika) VALUES (?, 'WZ', ?, ?)";
            PreparedStatement stmtDok = conn.prepareStatement(sqlDok, Statement.RETURN_GENERATED_KEYS);
            stmtDok.setString(1, "WZ/" + System.currentTimeMillis());
            stmtDok.setInt(2, idKontrahenta);
            stmtDok.setInt(3, idUsera);
            stmtDok.executeUpdate();

            ResultSet rsKey = stmtDok.getGeneratedKeys();
            int idDokWZ = 0;
            if (rsKey.next()) {
                idDokWZ = rsKey.getInt(1);
            }

            for (KoszykPozycja pozycjaWZ : koszyk) {
                int idProduktu = pozycjaWZ.getProdukt().getId();
                int potrzebne = pozycjaWZ.getIlosc();

                String checkSql = "SELECT stan_magazynowy FROM produkty WHERE id = ?";
                PreparedStatement stmtCheck = conn.prepareStatement(checkSql);
                stmtCheck.setInt(1, idProduktu);
                ResultSet rsCheck = stmtCheck.executeQuery();
                int aktualnyStan = 0;
                if (rsCheck.next()) {
                    aktualnyStan = rsCheck.getInt(1);
                }

                if (aktualnyStan < potrzebne) {
                    throw new SQLException("Za mało towaru: " + pozycjaWZ.getProdukt().getNazwa());
                }

                String sqlFIFO = "SELECT pd.id, pd.ilosc_pozostala, pd.cena_jednostkowa FROM pozycje_dokumentu pd JOIN dokumenty d ON pd.id_dokumentu = d.id WHERE pd.id_produktu = ? AND d.typ = 'PZ' AND pd.ilosc_pozostala > 0 ORDER BY d.data_utworzenia ASC";
                PreparedStatement stmtFIFO = conn.prepareStatement(sqlFIFO);
                stmtFIFO.setInt(1, idProduktu);
                ResultSet rsPartie = stmtFIFO.executeQuery();

                while (rsPartie.next() && potrzebne > 0) {
                    int idPZ = rsPartie.getInt("id");
                    int dostepne = rsPartie.getInt("ilosc_pozostala");
                    double koszt = rsPartie.getDouble("cena_jednostkowa");

                    int zabieramy = Math.min(potrzebne, dostepne);

                    String updPZ = "UPDATE pozycje_dokumentu SET ilosc_pozostala = ilosc_pozostala - ? WHERE id = ?";
                    PreparedStatement sUp = conn.prepareStatement(updPZ);
                    sUp.setInt(1, zabieramy);
                    sUp.setInt(2, idPZ);
                    sUp.executeUpdate();

                    String insWZ = "INSERT INTO pozycje_dokumentu (id_dokumentu, id_produktu, ilosc, ilosc_pozostala, cena_jednostkowa) VALUES (?, ?, ?, 0, ?)";
                    PreparedStatement sIn = conn.prepareStatement(insWZ);
                    sIn.setInt(1, idDokWZ);
                    sIn.setInt(2, idProduktu);
                    sIn.setInt(3, zabieramy);
                    sIn.setDouble(4, koszt);
                    sIn.executeUpdate();

                    potrzebne -= zabieramy;
                }

                String updStan = "UPDATE produkty SET stan_magazynowy = stan_magazynowy - ? WHERE id = ?";
                PreparedStatement sStan = conn.prepareStatement(updStan);
                sStan.setInt(1, pozycjaWZ.getIlosc());
                sStan.setInt(2, idProduktu);
                sStan.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
            }
            throw e;
        }
    }

    private Produkt mapujProdukt(ResultSet rs) throws SQLException {
        return new Produkt(
                rs.getInt("id"),
                rs.getString("nazwa"),
                rs.getString("kategoria"),
                rs.getInt("stan_magazynowy"),
                rs.getBigDecimal("cena_netto")
        );
    }
}