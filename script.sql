CREATE TABLE Ability (
    name VARCHAR(30) PRIMARY KEY,
    description VARCHAR(150)
);

CREATE TABLE Species (
    name VARCHAR(30) PRIMARY KEY
);

CREATE TABLE Resources (
    name VARCHAR(30) PRIMARY KEY,
    description VARCHAR(150)
);

CREATE TABLE Person (
    name VARCHAR(30) PRIMARY KEY,
    occupation VARCHAR(30),
    dob DATE,
    species_name VARCHAR(30),
    FOREIGN KEY (species_name) REFERENCES Species(name) ON DELETE CASCADE
);

CREATE TABLE Event (
    name VARCHAR(30) PRIMARY KEY,
    description VARCHAR(150)
);

CREATE TABLE Country (
    name VARCHAR(30) PRIMARY KEY,
    capital VARCHAR(30),
    location VARCHAR(30) UNIQUE
);

CREATE TABLE City (
    name VARCHAR(30),
    country_name VARCHAR(30),
    location VARCHAR(30),
    PRIMARY KEY (name, country_name),
    FOREIGN KEY (country_name) REFERENCES Country(name) ON DELETE CASCADE
);

CREATE TABLE GeographicMarker (
    name VARCHAR(30) PRIMARY KEY,
    location_name VARCHAR(30),
    FOREIGN KEY (location_name) REFERENCES Country(location) ON DELETE CASCADE
);

CREATE TABLE NaturalMarker (
    marker_name VARCHAR(30) PRIMARY KEY,
    discoverDate DATE,
    FOREIGN KEY (marker_name) REFERENCES GeographicMarker(name) ON DELETE CASCADE
);

CREATE TABLE ManMadeMarker (
    marker_name VARCHAR(30) PRIMARY KEY,
    builtDate DATE,
    FOREIGN KEY (marker_name) REFERENCES GeographicMarker(name) ON DELETE CASCADE
);

-- Ability relationships
CREATE TABLE Invented (
    ability_name VARCHAR(30),
    person_name VARCHAR(30),
    PRIMARY KEY (ability_name, person_name),
    FOREIGN KEY (ability_name) REFERENCES Ability(name) ON DELETE CASCADE,
    FOREIGN KEY (person_name) REFERENCES Person(name) ON DELETE CASCADE
);

CREATE TABLE Requires (
    ability_name VARCHAR(30),
    resource_name VARCHAR(30),
    PRIMARY KEY (ability_name, resource_name),
    FOREIGN KEY (ability_name) REFERENCES Ability(name) ON DELETE CASCADE,
    FOREIGN KEY (resource_name) REFERENCES Resources(name) ON DELETE CASCADE
);

CREATE TABLE Mastered (
    ability_name VARCHAR(30),
    species_name VARCHAR(30),
    PRIMARY KEY (ability_name, species_name),
    FOREIGN KEY (ability_name) REFERENCES Ability(name) ON DELETE CASCADE,
    FOREIGN KEY (species_name) REFERENCES Species(name) ON DELETE CASCADE
);

-- Person relationships
CREATE TABLE InvolvesEvent (
    person_name VARCHAR(30),
    event_name VARCHAR(30),
    PRIMARY KEY (person_name, event_name),
    FOREIGN KEY (event_name) REFERENCES Event(name) ON DELETE CASCADE,
    FOREIGN KEY (person_name) REFERENCES Person(name) ON DELETE CASCADE
);

-- Species relationships
CREATE TABLE Loves (
    resource_name VARCHAR(30),
    species_name VARCHAR(30),
    PRIMARY KEY (resource_name, species_name),
    FOREIGN KEY (resource_name) REFERENCES Resources(name) ON DELETE CASCADE,
    FOREIGN KEY (species_name) REFERENCES Species(name) ON DELETE CASCADE
);

-- Country relationships
CREATE TABLE LivesIn (
    species_name VARCHAR(30),
    country_name VARCHAR(30),
    PRIMARY KEY (species_name, country_name),
    FOREIGN KEY (species_name) REFERENCES Species(name) ON DELETE CASCADE,
    FOREIGN KEY (country_name) REFERENCES Country(name) ON DELETE CASCADE
);

CREATE TABLE InvolvesCountry (
    country_name VARCHAR(30),
    event_name VARCHAR(30),
    PRIMARY KEY (country_name, event_name),
    FOREIGN KEY (event_name) REFERENCES Event(name) ON DELETE CASCADE,
    FOREIGN KEY (country_name) REFERENCES Country(name) ON DELETE CASCADE
);

CREATE TABLE HasResource (
    resource_name VARCHAR(30),
    country_name VARCHAR(30),
    PRIMARY KEY (country_name, resource_name),
    FOREIGN KEY (resource_name) REFERENCES Resources(name) ON DELETE CASCADE,
    FOREIGN KEY (country_name) REFERENCES Country(name) ON DELETE CASCADE
);


INSERT INTO Ability (name, description) VALUES
	('Strength', 'Measures physical power and how much you can carry'),
	('Flight', 'Measures flying power and how fast you can fly'),
	('Wisdom', 'Measures perception, insight, and willpower'),
	('Charisma', 'Measures force of personality, persuasion, and leadership'),
	('Speed', 'Measures how far your character can move during a turn'),
	('Dexterity', 'Measures agility, reflexes, and balance');


INSERT INTO Species (name) VALUES
    ('Dwarf'),
    ('Gnome'),
    ('Dragonborn'),
    ('Halfling'),
    ('Tiefling');

INSERT INTO Person (name, occupation, dob, species_name) VALUES
    ('Lyra', 'Wizard', DATE '1010-04-23', 'Gnome'),
    ('Adam', 'Ranger', DATE '1010-04-23', 'Gnome'),
    ('Elara', 'Ranger', DATE '0934-10-30', 'Halfling'),
    ('Kaelen', 'Alchemist', DATE '2000-11-23', 'Dwarf'),
    ('Vespera', 'Warlock', DATE '0547-03-11', 'Halfling'),
    ('Thalion', 'Paladin', DATE '1975-07-23', 'Tiefling');

INSERT INTO Resources (name, description) VALUES
    ('Gold', 'The primary currency for buying gear and services'),
    ('Mana', 'Sometimes used in custom rules as an alternative to spell slots'),
    ('Rations', 'Food supplies needed during travel and long rests in the wilderness'),
    ('Potions', 'Healing potions or magical elixirs used in or out of combat'),
    ('Ammo', 'Ammunition for ranged weapons like bows or crossbows');


INSERT INTO Requires (ability_name, resource_name) VALUES
    ('Strength', 'Rations'),
    ('Wisdom', 'Mana'),
    ('Speed', 'Rations'),
    ('Speed', 'Ammo'),
    ('Dexterity', 'Potions');


INSERT INTO Mastered (ability_name, species_name) VALUES
    ('Strength', 'Dwarf'),
    ('Wisdom', 'Dwarf'),
    ('Speed', 'Dwarf'),
    ('Charisma', 'Dwarf'),
    ('Wisdom', 'Dragonborn'),
    ('Charisma', 'Dragonborn'),
    ('Wisdom', 'Tiefling'),
    ('Speed', 'Halfling'),
    ('Dexterity', 'Gnome'),
    ('Strength', 'Gnome');


INSERT INTO Invented (ability_name, person_name) VALUES
    ('Strength', 'Lyra'),
    ('Charisma', 'Lyra'),
    ('Flight', 'Lyra'),
    ('Wisdom', 'Lyra'),
    ('Speed', 'Lyra'),
    ('Dexterity', 'Lyra'),
    ('Wisdom', 'Kaelen'),
    ('Charisma', 'Kaelen'),
    ('Speed', 'Vespera'),
    ('Flight', 'Adam');



INSERT INTO Event (name, description) VALUES
    ('Forage Uprising', 'Dwarves rebelled against the dark king'),
    ('Battle of Twilight', 'Elves defended the moon grove'),
    ('The Mage Purge', 'A fearful king ordered the execution of all spellcasters after a magical uprising'),
    ('The Rise of the Dragonlords', 'A time when dragon-riding knights ruled over much of the continent'),
    ('The Night of Burning Stars', 'A celestial event rained fire across the world, believed to be a sign from the gods');


INSERT INTO Country (name, capital, location) VALUES
    ('Kingdom of Eldoria', 'Eldor City', 'Eldor Forest'),
    ('Elven Realms', 'Moonshade', 'Moonlit Glade'),
    ('Dragonlands', 'Drakspire', 'Dragonspire Mountains'),
    ('Celestial Empire', 'Starfall', 'Starfall Plains'),
    ('Dwarf Holds', 'Irondeep', 'Irondeep Mines');

INSERT INTO City (name, location, country_name) VALUES
    ('Eldor City', 'Eldor Forest', 'Kingdom of Eldoria'),
    ('Moonshade', 'Moonlit Glade', 'Elven Realms'),
    ('Drakspire', 'Dragonspire Mountains', 'Dragonlands'),
    ('Starfall', 'Starfall Plains', 'Celestial Empire'),
    ('Irondeep', 'Irondeep Mines', 'Dwarf Holds');


INSERT INTO GeographicMarker (name, location_name) VALUES
    ('Whispering Falls', 'Eldor Forest'),
    ('Moonlit Lake', 'Moonlit Glade'),
    ('Dragon’s Peak', 'Dragonspire Mountains'),
    ('Irondeep Cavern', 'Irondeep Mines'),
    ('Elvish Statue', 'Eldor Forest'),
    ('Moonlight Bridge', 'Moonlit Glade'),
    ('Dragonfang Gate', 'Dragonspire Mountains'),
    ('Starfall Observatory', 'Starfall Plains'),
    ('Dwarvish Minetracks', 'Irondeep Mines');

INSERT INTO NaturalMarker (marker_name, discoverDate) VALUES
    ('Whispering Falls', DATE '1526-06-27'),
    ('Moonlit Lake', DATE '1667-08-07'),
    ('Dragon’s Peak', DATE '1904-03-12'),
    ('Irondeep Cavern', DATE '1005-02-20');


INSERT INTO ManMadeMarker (marker_name, builtDate) VALUES
    ('Elvish Statue', DATE '1004-11-07'),
    ('Moonlight Bridge', DATE '0567-12-25'),
    ('Dragonfang Gate', DATE '1900-02-14'),
    ('Starfall Observatory', DATE '0985-08-19'),
    ('Dwarvish Minetracks', DATE '0426-02-20');


INSERT INTO LivesIn (country_name, species_name)
VALUES 
    ('Kingdom of Eldoria', 'Dwarf'),
    ('Elven Realms', 'Halfling'),
    ('Dwarf Holds', 'Gnome'),
    ('Dragonlands', 'Dragonborn'),
    ('Celestial Empire', 'Tiefling');

INSERT INTO InvolvesCountry (country_name, event_name) VALUES
    ('Kingdom of Eldoria', 'Forage Uprising'),
    ('Elven Realms', 'Battle of Twilight'),
    ('Kingdom of Eldoria', 'The Mage Purge'),
    ('Dragonlands', 'The Rise of the Dragonlords'),
    ('Celestial Empire', 'The Night of Burning Stars');
