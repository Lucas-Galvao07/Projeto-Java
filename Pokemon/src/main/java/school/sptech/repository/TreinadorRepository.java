package school.sptech.repository;


import school.sptech.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TreinadorRepository {
    
    public void salvar(Treinador treinador, List<Integer> idsPokemon) {
        String sqlTreinador = "INSERT INTO treinador (nome, tipo) VALUES (?, ?)";
        String sqlEquipe = "INSERT INTO equipe_pokemon (treinador_id, posicao, pokemon_api_id, nome_pokemon) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = ConexaoBanco.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idGerado;
                try (PreparedStatement ps = conn.prepareStatement(sqlTreinador, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, treinador.getNome());
                    ps.setString(2, (treinador instanceof Jogador) ? "JOGADOR" : "NPC");
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("Falha ao obter ID do treinador.");
                        idGerado = rs.getInt(1);
                        treinador.setId(idGerado);
                    }
                }
                
                if (treinador instanceof Jogador j) {
                    String sqlJog = "INSERT INTO jogador (treinador_id, vitorias, derrotas) VALUES (?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sqlJog)) {
                        ps.setInt(1, idGerado);
                        ps.setInt(2, j.getVitorias());
                        ps.setInt(3, j.getDerrotas());
                        ps.executeUpdate();
                    }
                } else if (treinador instanceof TreinadorNPC npc) {
                    String sqlNpc = "INSERT INTO treinador_npc (treinador_id, frase_desafio, especialidade, estrategia) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sqlNpc)) {
                        ps.setInt(1, idGerado);
                        ps.setString(2, npc.getFraseDesafio());
                        ps.setString(3, npc.getEspecialidade() != null ? npc.getEspecialidade().name() : null);
                        ps.setString(4, npc.getEstrategia().name());
                        ps.executeUpdate();
                    }
                }
                
                try (PreparedStatement ps = conn.prepareStatement(sqlEquipe)) {
                    for (int i = 0; i < idsPokemon.size(); i++) {
                        ps.setInt(1, idGerado);
                        ps.setInt(2, i + 1);
                        ps.setInt(3, idsPokemon.get(i));
                        ps.setString(4, "Pokemon-" + idsPokemon.get(i));
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new RuntimeException("Erro ao salvar treinador. Transação revertida.", e);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro de conexão com o banco.", e);
        }
    }
    
    public List<Treinador> listarTodos(String filtroNome) {
        List<Treinador> lista = new ArrayList<>();
        String sql = """
            SELECT t.id, t.nome, t.tipo, j.vitorias, j.derrotas,
                   n.frase_desafio, n.especialidade, n.estrategia
            FROM treinador t
            LEFT JOIN jogador j ON t.id = j.treinador_id
            LEFT JOIN treinador_npc n ON t.id = n.treinador_id
            WHERE t.nome LIKE ?
            ORDER BY t.nome
            """;
        
        try (Connection conn = ConexaoBanco.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + (filtroNome == null ? "" : filtroNome) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String nome = rs.getString("nome");
                    String tipo = rs.getString("tipo");
                    if ("JOGADOR".equals(tipo)) {
                        lista.add(new Jogador(id, nome, rs.getInt("vitorias"), rs.getInt("derrotas")));
                    } else {
                        String espStr = rs.getString("especialidade");
                        Tipo esp = espStr != null ? Tipo.valueOf(espStr) : null;
                        Estrategia est = Estrategia.valueOf(rs.getString("estrategia"));
                        lista.add(new TreinadorNPC(id, nome, rs.getString("frase_desafio"), esp, est));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar treinadores.", e);
        }
        return lista;
    }
    
    public List<Integer> buscarIdsEquipe(int treinadorId) {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT pokemon_api_id FROM equipe_pokemon WHERE treinador_id = ? ORDER BY posicao";
        try (Connection conn = ConexaoBanco.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, treinadorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("pokemon_api_id"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar equipe do treinador.", e);
        }
        return ids;
    }
    
    public void atualizarPlacar(Jogador jogador) {
        String sql = "UPDATE jogador SET vitorias = ?, derrotas = ? WHERE treinador_id = ?";
        try (Connection conn = ConexaoBanco.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jogador.getVitorias());
            ps.setInt(2, jogador.getDerrotas());
            ps.setInt(3, jogador.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar placar.", e);
        }
    }
}