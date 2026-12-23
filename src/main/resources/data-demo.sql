-- Donnees de demonstration (H2). Les identifiants sont generes automatiquement : 1, 2, 3...
-- Ordre d'insertion respecte les cles etrangeres : destination -> client -> voyage -> reservation -> paiement.

INSERT INTO destination (pays, ville, description) VALUES
 ('Tunisie', 'Djerba',   'Ile du sud tunisien : plages, souks et patrimoine'),
 ('Tunisie', 'Tozeur',   'Palmeraie, dunes et lac sale aux portes du Sahara'),
 ('France',  'Paris',    'Ville lumiere, tours et musees'),
 ('Turquie', 'Istanbul', 'Bosphore, bazars et mosquees entre deux continents'),
 ('Italie',  'Rome',     'Forum, fontaines et cuisine de quartier');

INSERT INTO client (nom, prenom, email, telephone) VALUES
 ('Chorbene', 'Rania',   'rania.chorbene@example.com',   '+216 20 123 456'),
 ('Ben Ali',  'Sami',    'sami.benali@example.com',      '+216 22 000 111'),
 ('Trabelsi', 'Yasmine', 'yasmine.trabelsi@example.com', '+216 98 456 321'),
 ('Gharbi',   'Mehdi',   'mehdi.gharbi@example.com',     '+216 55 710 204'),
 ('Jlassi',   'Amel',    'amel.jlassi@example.com',      '+216 29 880 342');

INSERT INTO voyage (titre, date_depart, date_retour, prix, places_disponibles, destination_id) VALUES
 ('Sejour detente a Djerba',          '2027-06-10', '2027-06-17', 1200, 20, 1),
 ('Oasis et dunes de Tozeur',         '2027-03-12', '2027-03-15',  450, 12, 2),
 ('Week-end a Paris',                 '2027-02-05', '2027-02-08',  980,  8, 3),
 ('Istanbul, entre deux continents',  '2027-04-20', '2027-04-27', 1350, 15, 4),
 ('Rome en famille',                  '2027-05-14', '2027-05-19', 1100, 10, 5),
 ('Djerba, escapade d''automne',      '2027-10-02', '2027-10-06',  760, 16, 1);

INSERT INTO reservation (date_reservation, nombre_personnes, statut, client_id, voyage_id) VALUES
 (CURRENT_DATE, 2, 'CONFIRMEE', 1, 1),
 (CURRENT_DATE, 2, 'CONFIRMEE', 2, 3),
 (CURRENT_DATE, 3, 'CONFIRMEE', 3, 4),
 (CURRENT_DATE, 4, 'CONFIRMEE', 4, 5),
 (CURRENT_DATE, 5, 'CONFIRMEE', 5, 2),
 (CURRENT_DATE, 1, 'ANNULEE',   1, 6),
 (CURRENT_DATE, 2, 'CONFIRMEE', 3, 1);

-- Totaux : r1 = 2400, r2 = 1960, r3 = 4050, r4 = 4400, r5 = 2250, r7 = 2400 (aucun paiement ne depasse le total)
INSERT INTO paiement (montant, date_paiement, methode, statut, reservation_id) VALUES
 (1200, CURRENT_DATE, 'CARTE',    'ACCEPTE', 1),
 ( 600, CURRENT_DATE, 'VIREMENT', 'ACCEPTE', 1),
 (1960, CURRENT_DATE, 'CARTE',    'ACCEPTE', 2),
 (2000, CURRENT_DATE, 'VIREMENT', 'ACCEPTE', 3),
 (4400, CURRENT_DATE, 'CARTE',    'ACCEPTE', 4),
 ( 900, CURRENT_DATE, 'CARTE',    'ACCEPTE', 5),
 (2400, CURRENT_DATE, 'VIREMENT', 'ACCEPTE', 7);
