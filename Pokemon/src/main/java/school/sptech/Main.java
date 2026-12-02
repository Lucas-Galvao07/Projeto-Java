package school.sptech;

import school.sptech.api.CacheApi;
import school.sptech.api.PokeApiClient;
import school.sptech.model.*;
import school.sptech.repository.TreinadorRepository;
import school.sptech.service.*;
import school.sptech.ui.TelaBatalha;

import javax.swing.*;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        Random random = new Random();
        CacheApi cache = new CacheApi();
        PokeApiClient apiClient = new PokeApiClient(cache);
        TabelaTipos tabelaTipos = new TabelaTipos(apiClient);
        DanoService danoService = new DanoService(tabelaTipos, random);
        SeletorGolpes seletorGolpes = new SeletorGolpes();
        PokemonService pokemonService = new PokemonService(apiClient, seletorGolpes);
        TreinadorRepository repository = new TreinadorRepository();
        TreinadorService treinadorService = new TreinadorService(repository, pokemonService, random);
        BatalhaService batalhaService = new BatalhaService(danoService, repository, random);
        
        Jogador jogador = new Jogador(0, "Ash", 0, 0);
        jogador.adicionarPokemon(pokemonService.criarPokemon("giratina-altered"));
        jogador.adicionarPokemon(pokemonService.criarPokemon("charizard"));
        jogador.adicionarPokemon(pokemonService.criarPokemon("venusaur"));
        jogador.adicionarPokemon(pokemonService.criarPokemon("blastoise"));
        
        TreinadorNPC npc = treinadorService.sortearAdversario();
        Batalha batalha = new Batalha(jogador, npc);
        
        SwingUtilities.invokeLater(() -> {
            TelaBatalha tela = new TelaBatalha(batalha, batalhaService);
            tela.setVisible(true);
        });
    }
}