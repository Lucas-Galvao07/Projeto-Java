DROP DATABASE IF EXISTS pokebatalha;
CREATE DATABASE IF NOT EXISTS pokebatalha CHARACTER SET utf8mb4;
USE pokebatalha;

CREATE TABLE treinador (
id INT AUTO_INCREMENT PRIMARY KEY,
nome VARCHAR(60) NOT NULL UNIQUE,
tipo ENUM('JOGADOR','NPC') NOT NULL
);

CREATE TABLE jogador (
treinador_id INT PRIMARY KEY,
vitorias INT NOT NULL DEFAULT 0,
derrotas INT NOT NULL DEFAULT 0,
FOREIGN KEY (treinador_id) REFERENCES treinador(id) ON DELETE CASCADE
);

CREATE TABLE treinador_npc (
treinador_id  INT PRIMARY KEY,
frase_desafio VARCHAR(200) NOT NULL,
especialidade VARCHAR(20),
estrategia ENUM('ALEATORIA','MAIOR_DANO') NOT NULL,
FOREIGN KEY (treinador_id) REFERENCES treinador(id) ON DELETE CASCADE
);

CREATE TABLE equipe_pokemon (
treinador_id INT NOT NULL,
posicao TINYINT NOT NULL,
pokemon_api_id INT NOT NULL,
nome_pokemon VARCHAR(60) NOT NULL,
PRIMARY KEY (treinador_id, posicao),
CHECK (posicao BETWEEN 1 AND 6),
FOREIGN KEY (treinador_id) REFERENCES treinador(id) ON DELETE CASCADE
);

USE pokebatalha;

-- 1. Inserção na tabela base
INSERT INTO treinador (id, nome, tipo) VALUES
(3, 'Lt. Surge', 'NPC'),
(4, 'Erika', 'NPC'),
(5, 'Koga', 'NPC'),
(6, 'Sabrina', 'NPC'),
(7, 'Giovanni', 'NPC');

-- 2. Dados específicos de NPC
INSERT INTO treinador_npc (treinador_id, frase_desafio, especialidade, estrategia) VALUES
(3, 'Prepare-se para levar um choque!', 'ELETRICO', 'MAIOR_DANO'),
(4, 'A natureza é bela, mas também implacável.', 'GRAMA', 'ALEATORIA'),
(5, 'Ninguém escapa das minhas técnicas ninja!', 'VENENO', 'ALEATORIA'),
(6, 'Eu já previ a sua derrota.', 'PSIQUICO', 'MAIOR_DANO'),
(7, 'Você ousa desafiar o líder da Equipe Rocket?', 'TERRA', 'MAIOR_DANO');

-- 3. Equipes (IDs oficiais da PokéAPI)
INSERT INTO equipe_pokemon (treinador_id, posicao, pokemon_api_id, nome_pokemon) VALUES
-- Lt. Surge
(3, 1, 100, 'Voltorb'),
(3, 2, 25,  'Pikachu'),
(3, 3, 26,  'Raichu'),
-- Erika
(4, 1, 71,  'Victreebel'),
(4, 2, 114, 'Tangela'),
(4, 3, 45,  'Vileplume'),
-- Koga
(5, 1, 109, 'Koffing'),
(5, 2, 89,  'Muk'),
(5, 3, 110, 'Weezing'),
-- Sabrina
(6, 1, 64,  'Kadabra'),
(6, 2, 122, 'Mr. Mime'),
(6, 3, 65,  'Alakazam'),
-- Giovanni
(7, 1, 111, 'Rhyhorn'),
(7, 2, 51,  'Dugtrio'),
(7, 3, 34,  'Nidoking');