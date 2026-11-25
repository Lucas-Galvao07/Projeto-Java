package school.sptech.model;

import java.util.ArrayList;
import java.util.List;

public abstract class Treinador {
    private final List<Pokemon> equipe = new ArrayList<>();
    private int id;
    private String nome;
    
    protected Treinador(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }
    
    public void adicionarPokemon(Pokemon pokemon) {
        if (equipe.size() >= 6) {
            throw new IllegalStateException("A equipe já possui o máximo de 6 Pokémon.");
        }
        equipe.add(pokemon);
    }
    
    public Pokemon getProximoDisponivel() {
        return equipe.stream()
                .filter(p -> !p.estaDesmaiado())
                .findFirst()
                .orElse(null);
    }
    
    public boolean temPokemonDisponivel() {
        return getProximoDisponivel() != null;
    }
    
    public abstract String getResumo();
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getNome() {
        return nome;
    }
    
    public void setNome(String nome) {
        this.nome = nome;
    }
    
    public List<Pokemon> getEquipe() {
        return equipe;
    }
}