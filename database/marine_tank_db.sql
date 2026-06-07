DROP DATABASE IF EXISTS marine_tank_db;
CREATE DATABASE marine_tank_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE marine_tank_db;


CREATE TABLE tanks (
    id                BIGINT          NOT NULL AUTO_INCREMENT,
    name              VARCHAR(255)    NOT NULL,
    volume_liters     DOUBLE,
    tank_type         VARCHAR(50),
    water_temperature DOUBLE,
    salinity          DOUBLE,
    description       TEXT,
    setup_date        DATE,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE fish (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(255) NOT NULL,
    species     VARCHAR(255),
    care_level  VARCHAR(50),
    max_size_cm DOUBLE,
    description TEXT,
    tank_id     BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT fk_fish_tank FOREIGN KEY (tank_id) REFERENCES tanks (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE corals (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    name           VARCHAR(255) NOT NULL,
    species        VARCHAR(255),
    coral_type     VARCHAR(50),
    lighting_needs VARCHAR(50),
    care_level     VARCHAR(50),
    description    TEXT,
    tank_id        BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT fk_corals_tank FOREIGN KEY (tank_id) REFERENCES tanks (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO tanks (id, name, volume_liters, tank_type, water_temperature, salinity, description, setup_date) VALUES
(1, 'Red Sea Nano Reef',      120,  'REEF',      26.5, 35.0, 'A thriving nano reef filled with colorful LPS and soft corals. Runs a Hydra 26 LED and two Hydor Koralia powerheads.', '2023-06-15'),
(2, 'Indo-Pacific Display',   400,  'FOWLR',     25.0, 34.5, 'Large FOWLR system showcasing Indo-Pacific tang species. Sump with refugium keeps nutrient levels stable.', '2022-03-20'),
(3, 'Caribbean Biotope Reef', 250,  'REEF',      27.0, 35.5, 'Caribbean-themed reef with native fish and hard coral species. Aragonite sand bed and live rock aquascaping.', '2024-01-10');

INSERT INTO fish (id, name, species, care_level, max_size_cm, description, tank_id) VALUES
(1, 'Nemo',          'Amphiprion ocellaris',  'BEGINNER',     11,  'Classic orange clownfish, very hardy and excellent for beginners. Hosting in a Frogspawn coral.',                    1),
(2, 'Royal Gramma',  'Gramma loreto',         'BEGINNER',     8,   'Striking purple and yellow coloration. Peaceful reef-safe fish that hides in rock crevices.',                        1),
(3, 'Purple Tang',   'Zebrasoma xanthurum',   'INTERMEDIATE', 25,  'Deep purple coloration with a yellow tail. Excellent algae grazer, needs plenty of swimming space.',               2),
(4, 'Naso Tang',     'Naso lituratus',        'INTERMEDIATE', 45,  'Distinctive orange lips and streamer tail filaments. A showpiece fish requiring a large aquarium.',                 2),
(5, 'Flame Angelfish','Centropyge loricula',  'INTERMEDIATE', 10,  'Brilliant red-orange body with black vertical stripes. May nip at LPS corals; monitor behavior.',                  3),
(6, 'Firefish Goby', 'Nemateleotris magnifica','BEGINNER',     9,   'Elegant fish with a long dorsal fin. Peaceful and reef-safe; may jump so a lid is recommended.',                   3);

INSERT INTO corals (id, name, species, coral_type, lighting_needs, care_level, description, tank_id) VALUES
(1, 'Acropora Colony',    'Acropora millepora',     'SPS',  'HIGH',   'EXPERT',       'Fast-growing branching SPS coral with bright green polyps. Requires pristine water quality and high flow.',     1),
(2, 'Hammer Coral',       'Euphyllia ancora',       'LPS',  'MEDIUM', 'INTERMEDIATE', 'Iconic LPS with hammer-shaped tentacle tips. Moderate flow needed; will sting neighboring corals.',           1),
(3, 'Duncan Coral',       'Duncanopsammia axifuga', 'LPS',  'MEDIUM', 'BEGINNER',     'Fast-growing branching LPS that readily splits heads. Very forgiving of water parameter fluctuations.',      2),
(4, 'Leather Toadstool',  'Sarcophyton glaucum',    'SOFT', 'LOW',    'BEGINNER',     'Hardy soft coral that periodically sloughs a waxy coat while morphing. Releases chemicals into the water.',  2),
(5, 'Frogspawn Coral',    'Euphyllia divisa',       'LPS',  'MEDIUM', 'INTERMEDIATE', 'Branching LPS with bubble-like tentacle tips resembling frog eggs. Hosting the clownfish in tank 1.',        3),
(6, 'Zoanthid Colony',    'Zoanthus sp.',           'SOFT', 'MEDIUM', 'BEGINNER',     'Colorful button polyp colony. Extremely hardy but can be toxic — handle with gloves.',                       3);
