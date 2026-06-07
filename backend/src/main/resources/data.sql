INSERT INTO tanks (id, name, volume_liters, tank_type, water_temperature, salinity, description, setup_date) VALUES
(1, 'Red Sea Nano Reef',      120,  'REEF',      26.5, 35.0, 'A thriving nano reef filled with colorful LPS and soft corals.',      '2023-06-15'),
(2, 'Indo-Pacific Display',   400,  'FOWLR',     25.0, 34.5, 'Large FOWLR system showcasing Indo-Pacific tang species.',            '2022-03-20'),
(3, 'Caribbean Biotope Reef', 250,  'REEF',      27.0, 35.5, 'Caribbean-themed reef with native fish and hard coral species.',      '2024-01-10');

INSERT INTO fish (id, name, species, care_level, max_size_cm, description, tank_id) VALUES
(1, 'Nemo',           'Amphiprion ocellaris',   'BEGINNER',     11,  'Classic orange clownfish, very hardy and excellent for beginners.',   1),
(2, 'Royal Gramma',   'Gramma loreto',           'BEGINNER',     8,   'Striking purple and yellow coloration. Peaceful reef-safe fish.',      1),
(3, 'Purple Tang',    'Zebrasoma xanthurum',     'INTERMEDIATE', 25,  'Deep purple coloration with a yellow tail. Excellent algae grazer.',  2),
(4, 'Naso Tang',      'Naso lituratus',          'INTERMEDIATE', 45,  'Distinctive orange lips and streamer tail filaments.',                2),
(5, 'Flame Angelfish','Centropyge loricula',     'INTERMEDIATE', 10,  'Brilliant red-orange body with black vertical stripes.',              3),
(6, 'Firefish Goby',  'Nemateleotris magnifica', 'BEGINNER',     9,   'Elegant fish with a long dorsal fin. Peaceful and reef-safe.',        3);

INSERT INTO corals (id, name, species, coral_type, lighting_needs, care_level, description, tank_id) VALUES
(1, 'Acropora Colony',   'Acropora millepora',     'SPS',  'HIGH',   'EXPERT',       'Fast-growing branching SPS coral. Requires pristine water quality.',    1),
(2, 'Hammer Coral',      'Euphyllia ancora',       'LPS',  'MEDIUM', 'INTERMEDIATE', 'Iconic LPS with hammer-shaped tentacle tips. Moderate flow needed.',   1),
(3, 'Duncan Coral',      'Duncanopsammia axifuga', 'LPS',  'MEDIUM', 'BEGINNER',     'Fast-growing branching LPS. Very forgiving of water parameters.',       2),
(4, 'Leather Toadstool', 'Sarcophyton glaucum',    'SOFT', 'LOW',    'BEGINNER',     'Hardy soft coral that periodically sloughs a waxy coat.',              2),
(5, 'Frogspawn Coral',   'Euphyllia divisa',       'LPS',  'MEDIUM', 'INTERMEDIATE', 'Branching LPS with bubble-like tentacle tips.',                         3),
(6, 'Zoanthid Colony',   'Zoanthus sp.',           'SOFT', 'MEDIUM', 'BEGINNER',     'Colorful button polyp colony. Extremely hardy.',                        3);

ALTER TABLE tanks  ALTER COLUMN id RESTART WITH 4;
ALTER TABLE fish   ALTER COLUMN id RESTART WITH 7;
ALTER TABLE corals ALTER COLUMN id RESTART WITH 7;
