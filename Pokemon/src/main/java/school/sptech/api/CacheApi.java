package school.sptech.api;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CacheApi {
    private final Map<String, String> memoria = new ConcurrentHashMap<>();
    private final Path diretorioCache = Path.of("cache");
    
    public CacheApi() {
        try {
            Files.createDirectories(diretorioCache);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao criar diretório de cache", e);
        }
    }
    
    public String get(String chave) {
        if (memoria.containsKey(chave)) {
            return memoria.get(chave);
        }
        Path arquivo = diretorioCache.resolve(sanitizar(chave) + ".json");
        if (Files.exists(arquivo)) {
            try {
                String json = Files.readString(arquivo);
                memoria.put(chave, json);
                return json;
            } catch (IOException ignored) {
            }
        }
        return null;
    }
    
    public void put(String chave, String json) {
        memoria.put(chave, json);
        Path arquivo = diretorioCache.resolve(sanitizar(chave) + ".json");
        try {
            Files.writeString(arquivo, json);
        } catch (IOException ignored) {
        }
    }
    
    private String sanitizar(String chave) {
        return chave.replaceAll("[^a-zA-Z0-9_-]", "_");
    }
}