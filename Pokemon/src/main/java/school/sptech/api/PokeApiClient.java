package school.sptech.api;

import school.sptech.api.dto.GolpeDTO;
import school.sptech.api.dto.PokemonDTO;
import school.sptech.api.dto.TipoDTO;
import com.google.gson.Gson;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class PokeApiClient {
    private static final String BASE_URL = "https://pokeapi.co/api/v2/";
    private final HttpClient httpClient;
    private final Gson gson;
    private final CacheApi cache;
    
    public PokeApiClient(CacheApi cache) {
        this.cache = cache;
        this.gson = new Gson();
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }
    
    public PokemonDTO buscarPokemon(String idOuNome) {
        String json = buscarJson("pokemon/" + idOuNome.toLowerCase().trim());
        return gson.fromJson(json, PokemonDTO.class);
    }
    
    public GolpeDTO buscarGolpe(String idOuNome) {
        String json = buscarJson("move/" + idOuNome.toLowerCase().trim());
        return gson.fromJson(json, GolpeDTO.class);
    }
    
    public TipoDTO buscarTipo(String nome) {
        String json = buscarJson("type/" + nome.toLowerCase().trim());
        return gson.fromJson(json, TipoDTO.class);
    }
    
    private String buscarJson(String endpoint) {
        String cached = cache.get(endpoint);
        if (cached != null) {
            return cached;
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + endpoint))
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new RuntimeException("Erro na PokéAPI (" + response.statusCode() + "): " + endpoint);
            }
            cache.put(endpoint, response.body());
            return response.body();
        } catch (Exception e) {
            throw new RuntimeException("Falha ao consultar PokéAPI: " + endpoint, e);
        }
    }
}