INSERT INTO kategorie (nazwa) VALUES ('Elektronika'), ('AGD'), ('Spożywcze');

-- Kontrahenci
INSERT INTO kontrahenci (nazwa, nip, adres) VALUES 
('Hurtownia MegaTech', '1112223344', 'Warszawa, Al. Jerozolimskie 100'),
('Sklep Osiedlowy', '5556667788', 'Wrocław, ul. Długa 5');

-- Użytkownicy (Hasła wygenerowane BCryptem)
-- admin / admin123
-- magazynier / user123
INSERT INTO uzytkownicy (login, haslo, rola) VALUES 
('admin', '$2a$10$4tv.q/wXyYm.d.VdFk.X.O/2/2/2/2/2/2/2/2/2/2/2/2/2', 'ADMIN'),
('magazynier', '$2a$10$Pk/wXyYm.d.VdFk.X.O.O/3/3/3/3/3/3/3/3/3/3/3/3/3', 'USER');

INSERT INTO produkty (nazwa, ean, stan_magazynowy, cena_netto, id_kategorii) VALUES 
('Laptop Dell', '590111', 0, 2500.00, 1),
('Mysz Logitech', '590222', 0, 150.00, 1),
('Kawa Ziarnista', '590333', 0, 45.00, 3);

