package school.sptech.service;

import school.sptech.model.*;
import school.sptech.repository.TreinadorRepository;

import java.util.List;
import java.util.Random;

public class TreinadorService {
    private final TreinadorRepository repository;
    private final PokemonService pokemonService;
    private final Random random;
    
    public TreinadorService(TreinadorRepository repository, PokemonService pokemonService, Random random) {
        this.repository = repository;
        this.pokemonService = pokemonService;
        this.random = random;
    }
    
    public void cadastrar(Treinador treinador, List<Integer> idsPokemon) {
        if (treinador.getNome() == null || treinador.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome do treinador é obrigatório.");
        }
        if (idsPokemon == null || idsPokemon.isEmpty() || idsPokemon.size() > 6) {
            throw new IllegalArgumentException("A equipe deve ter entre 1 e 6 Pokémon.");
        }
        repository.salvar(treinador, idsPokemon);
    }
    
    public List<Treinador> listar(String filtro) {
        return repository.listarTodos(filtro);
    }
    
    public void carregarEquipe(Treinador treinador) {
        treinador.getEquipe().clear();
        List<Integer> ids = repository.buscarIdsEquipe(treinador.getId());
        for (Integer id : ids) {
            treinador.adicionarPokemon(pokemonService.criarPokemon(String.valueOf(id)));
        }
    }
    
    public TreinadorNPC sortearAdversario() {
        List<TreinadorNPC> npcs = repository.listarTodos("").stream()
                .filter(t -> t instanceof TreinadorNPC)
                .map(t -> (TreinadorNPC) t)
                .toList();
        
        if (npcs.isEmpty()) {
            throw new IllegalStateException("Nenhum treinador NPC cadastrado no banco.");
        }
        TreinadorNPC sorteado = npcs.get(random.nextInt(npcs.size()));
        carregarEquipe(sorteado);
        return sorteado;
    }
}