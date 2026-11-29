package school.sptech.service;

import school.sptech.api.PokeApiClient;
import school.sptech.api.dto.RecursoDTO;
import school.sptech.api.dto.TipoDTO;
import school.sptech.model.Tipo;

import java.util.EnumMap;
import java.util.Map;

public class TabelaTipos {
    private final Map<Tipo, Map<Tipo, Double>> matriz = new EnumMap<>(Tipo.class);
    
    public TabelaTipos(PokeApiClient apiClient) {
        carregarDaApi(apiClient);
    }
    
    private void carregarDaApi(PokeApiClient apiClient) {
        String[] nomesApi = {
                "normal", "fire", "water", "grass", "electric", "ice",
                "fighting", "poison", "ground", "flying", "psychic", "bug",
                "rock", "ghost", "dragon", "dark", "steel", "fairy"
        };
        for (String nome : nomesApi) {
            Tipo atacante = Tipo.fromApi(nome);
            Map<Tipo, Double> relacoes = new EnumMap<>(Tipo.class);
            TipoDTO dto = apiClient.buscarTipo(nome);
            if (dto != null && dto.damageRelations() != null) {
                for (RecursoDTO r : dto.damageRelations().doubleDamageTo()) {
                    relacoes.put(Tipo.fromApi(r.name()), 2.0);
                }
                for (RecursoDTO r : dto.damageRelations().halfDamageTo()) {
                    relacoes.put(Tipo.fromApi(r.name()), 0.5);
                }
                for (RecursoDTO r : dto.damageRelations().noDamageTo()) {
                    relacoes.put(Tipo.fromApi(r.name()), 0.0);
                }
            }
            matriz.put(atacante, relacoes);
        }
    }
    
    public double calcularMultiplicador(Tipo golpe, Tipo defPrimario, Tipo defSecundario) {
        Map<Tipo, Double> rel = matriz.getOrDefault(golpe, Map.of());
        double mult = rel.getOrDefault(defPrimario, 1.0);
        if (defSecundario != null) {
            mult *= rel.getOrDefault(defSecundario, 1.0);
        }
        return mult;
    }
}