package school.sptech.service;

import school.sptech.api.PokeApiClient;
import school.sptech.api.dto.PokemonDTO;
import school.sptech.model.*;

import java.util.Comparator;
import java.util.List;

public class PokemonService {
    private final PokeApiClient apiClient;
    private final SeletorGolpes seletorGolpes;
    
    public PokemonService(PokeApiClient apiClient, SeletorGolpes seletorGolpes) {
        this.apiClient = apiClient;
        this.seletorGolpes = seletorGolpes;
    }
    
    public Pokemon criarPokemon(String idOuNome) {
        PokemonDTO dto = apiClient.buscarPokemon(idOuNome);
        
        int hp = extrairStat(dto, "hp");
        int atk = extrairStat(dto, "attack");
        int def = extrairStat(dto, "defense");
        int spa = extrairStat(dto, "special-attack");
        int spd = extrairStat(dto, "special-defense");
        int spe = extrairStat(dto, "speed");
        Atributos base = new Atributos(hp, atk, def, spa, spd, spe);
        
        List<Tipo> tipos = dto.types().stream()
                .sorted(Comparator.comparingInt(PokemonDTO.TypeSlot::slot))
                .map(t -> Tipo.fromApi(t.type().name()))
                .toList();
        
        Tipo t1 = tipos.get(0);
        Tipo t2 = tipos.size() > 1 ? tipos.get(1) : null;
        
        List<String> candidatos = dto.moves().stream()
                .filter(m -> m.versionGroupDetails().stream()
                        .anyMatch(v -> "level-up".equals(v.learnMethod().name()) ||
                                "machine".equals(v.learnMethod().name())))
                .map(m -> m.move().name())
                .distinct()
                .limit(40) // Limite prático para evitar dezenas de requisições no 1º acesso
                .toList();
        
        EspeciePokemon especie = new EspeciePokemon(
                dto.id(),
                dto.name(),
                t1,
                t2,
                base,
                dto.sprites() != null ? dto.sprites().frontDefault() : null,
                dto.sprites() != null ? dto.sprites().backDefault() : null,
                candidatos
        );
        
        List<DadosGolpe> golpes = seletorGolpes.selecionar(especie, apiClient);
        return new Pokemon(especie, golpes);
    }
    
    private int extrairStat(PokemonDTO dto, String nomeStat) {
        return dto.stats().stream()
                .filter(s -> nomeStat.equalsIgnoreCase(s.stat().name()))
                .mapToInt(PokemonDTO.StatSlot::baseStat)
                .findFirst()
                .orElse(50);
    }
}