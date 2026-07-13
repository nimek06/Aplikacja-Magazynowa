DELIMITER //

-- 1. Blokada usuwania produktu ze stanem > 0
CREATE TRIGGER IF NOT EXISTS blokada_usuniecia_produktu
BEFORE DELETE ON produkty
FOR EACH ROW
BEGIN
    IF OLD.stan_magazynowy > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'BŁĄD: Nie można usunąć produktu, który ma dodatni stan magazynowy!';
    END IF;
END;
//

-- 2. Logowanie zmian stanu
CREATE TRIGGER IF NOT EXISTS po_aktualizacji_stanu
AFTER UPDATE ON produkty
FOR EACH ROW
BEGIN
    IF OLD.stan_magazynowy != NEW.stan_magazynowy THEN
        INSERT INTO logi_magazynowe (id_produktu, stara_ilosc, nowa_ilosc, komunikat)
        VALUES (OLD.id, OLD.stan_magazynowy, NEW.stan_magazynowy, 'Zmiana stanu magazynowego');
    END IF;
END;
//

-- 3. Logowanie zmian nazwy/ceny
CREATE TRIGGER IF NOT EXISTS log_zmiana_produktu
AFTER UPDATE ON produkty
FOR EACH ROW
BEGIN
    IF OLD.nazwa != NEW.nazwa THEN
        INSERT INTO logi_magazynowe (id_produktu, stara_ilosc, nowa_ilosc, komunikat)
        VALUES (NEW.id, NEW.stan_magazynowy, NEW.stan_magazynowy, CONCAT('Zmiana nazwy: ', OLD.nazwa, ' -> ', NEW.nazwa));
    END IF;
    IF OLD.cena_netto != NEW.cena_netto THEN
         INSERT INTO logi_magazynowe (id_produktu, stara_ilosc, nowa_ilosc, komunikat)
        VALUES (NEW.id, NEW.stan_magazynowy, NEW.stan_magazynowy, CONCAT('Zmiana ceny: ', OLD.cena_netto, ' -> ', NEW.cena_netto));
    END IF;
END;
//

-- 4. Logowanie dodania produktu
CREATE TRIGGER IF NOT EXISTS log_dodanie_produktu
AFTER INSERT ON produkty
FOR EACH ROW
BEGIN
    INSERT INTO logi_magazynowe (id_produktu, stara_ilosc, nowa_ilosc, komunikat)
    VALUES (NEW.id, 0, NEW.stan_magazynowy, CONCAT('Utworzono nową kartotekę: ', NEW.nazwa));
END;
//

-- 5. Logowanie usunięcia produktu
CREATE TRIGGER IF NOT EXISTS log_usuniecie_produktu
AFTER DELETE ON produkty
FOR EACH ROW
BEGIN
    INSERT INTO logi_magazynowe (id_produktu, stara_ilosc, nowa_ilosc, komunikat)
    VALUES (OLD.id, OLD.stan_magazynowy, 0, CONCAT('Usunięto kartotekę: ', OLD.nazwa));
END;
//

-- 6. Blokada i logowanie dokumentów/kontrahentów
CREATE TRIGGER IF NOT EXISTS blokada_usuniecia_kontrahenta
BEFORE DELETE ON kontrahenci
FOR EACH ROW
BEGIN
    IF EXISTS (SELECT 1 FROM dokumenty WHERE id_kontrahenta = OLD.id) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'BŁĄD: Nie można usunąć kontrahenta z historią!';
    END IF;
END;
//

CREATE TRIGGER IF NOT EXISTS log_nowy_dokument
AFTER INSERT ON dokumenty
FOR EACH ROW
BEGIN
    INSERT INTO logi_magazynowe (id_produktu, stara_ilosc, nowa_ilosc, komunikat)
    VALUES (NULL, 0, 0, CONCAT('Utworzono dokument ', NEW.typ, ': ', NEW.numer_dokumentu));
END;
//


-- 8. Logowanie dodania użytkownika
CREATE TRIGGER IF NOT EXISTS log_dodanie_uzytkownika
AFTER INSERT ON uzytkownicy
FOR EACH ROW
BEGIN
    INSERT INTO logi_magazynowe (id_produktu, stara_ilosc, nowa_ilosc, komunikat)
    VALUES (NULL, 0, 0, CONCAT('Dodano pracownika: ', NEW.login, ' [', NEW.rola, ']'));
END;
//

-- 9. Logowanie usunięcia użytkownika
CREATE TRIGGER IF NOT EXISTS log_usuniecie_uzytkownika
AFTER DELETE ON uzytkownicy
FOR EACH ROW
BEGIN
    INSERT INTO logi_magazynowe (id_produktu, stara_ilosc, nowa_ilosc, komunikat)
    VALUES (NULL, 0, 0, CONCAT('Usunięto pracownika: ', OLD.login));
END;
//

DELIMITER ;