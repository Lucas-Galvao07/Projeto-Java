package school.sptech.service;

import school.sptech.api.PokeApiClient;
import school.sptech.api.dto.GolpeDTO;
import school.sptech.model.*;

import java.util.*;

public class SeletorGolpes {
    private static final Set<String> EXCLUIDOS = Set.of(
            "explosion", "self-destruct", "hyper-beam", "giga-impact",
            "solar-beam", "dream-eater", "focus-punch", "last-resort",
            "future-sight", "fake-out", "snore"
    );
    
    public List<DadosGolpe> selecionar(EspeciePokemon especie, PokeApiClient apiClient) {
        List<DadosGolpe> validos = new ArrayList<>();
        for (String nomeGolpe : especie.golpesCandidatos()) {
            if (EXCLUIDOS.contains(nomeGolpe.toLowerCase())) continue;
            
            GolpeDTO dto = apiClient.buscarGolpe(nomeGolpe);
            if (dto == null || dto.power() == null || dto.power() <= 0) continue;
            if (dto.damageClass() == null || "status".equalsIgnoreCase(dto.damageClass().name())) continue;
            if (dto.meta() != null && dto.meta().minHits() != null && dto.meta().minHits() > 1) continue;
            
            int acc = (dto.accuracy() != null) ? dto.accuracy() : 100;
            validos.add(new DadosGolpe(
                    dto.name(),
                    Tipo.fromApi(dto.type().name()),
                    dto.power(),
                    acc,
                    dto.pp(),
                    CategoriaDano.fromApi(dto.damageClass().name())
            ));
        }
        
        if (validos.isEmpty()) {
            return List.of(new DadosGolpe("struggle", Tipo.NORMAL, 50, 100, 1, CategoriaDano.FISICO));
        }
        
        List<DadosGolpe> escolhidos = new ArrayList<>();
        Map<Tipo, Integer> contagemTipos = new EnumMap<>(Tipo.class);
        
        // 1ª vaga: maior pontuação com STAB (se houver)
        DadosGolpe primeiro = validos.stream()
                .filter(g -> especie.possuiTipo(g.tipo()))
                .max(Comparator.comparingDouble((DadosGolpe g) -> pontuar(g, especie))
                        .thenComparing(DadosGolpe::nome))
                .orElseGet(() -> validos.stream()
                        .max(Comparator.comparingDouble((DadosGolpe g) -> pontuar(g, especie))
                                .thenComparing(DadosGolpe::nome))
                        .get());
        
        escolhidos.add(primeiro);
        contagemTipos.merge(primeiro.tipo(), 1, Integer::sum);
        
        // 2ª, 3ª e 4ª vagas
        while (escolhidos.size() < 4 && escolhidos.size() < validos.size()) {
            boolean quartaVagaSemConfiavel = (escolhidos.size() == 3) &&
                    escolhidos.stream().noneMatch(g -> g.precisao() >= 95 && g.ppMaximo() >= 15);
            
            DadosGolpe proximo = validos.stream()
                    .filter(g -> !escolhidos.contains(g))
                    .filter(g -> !quartaVagaSemConfiavel || (g.precisao() >= 95 && g.ppMaximo() >= 15))
                    .max(Comparator.comparingDouble((DadosGolpe g) -> {
                        int rep = contagemTipos.getOrDefault(g.tipo(), 0);
                        return pontuar(g, especie) * Math.pow(0.5, rep);
                    }).thenComparing(DadosGolpe::nome))
                    .orElse(null);
            
            if (proximo == null && quartaVagaSemConfiavel) {
                // Fallback se nenhum tiver precisão >= 95 e PP >= 15
                proximo = validos.stream()
                        .filter(g -> !escolhidos.contains(g))
                        .max(Comparator.comparingDouble((DadosGolpe g) -> {
                            int rep = contagemTipos.getOrDefault(g.tipo(), 0);
                            return pontuar(g, especie) * Math.pow(0.5, rep);
                        }).thenComparing(DadosGolpe::nome))
                        .orElse(null);
            }
            
            if (proximo == null) break;
            escolhidos.add(proximo);
            contagemTipos.merge(proximo.tipo(), 1, Integer::sum);
        }
        
        return escolhidos;
    }
    
    private double pontuar(DadosGolpe g, EspeciePokemon especie) {
        double stab = especie.possuiTipo(g.tipo()) ? 1.5 : 1.0;
        Atributos base = especie.atributosBase();
        double aCat = (g.categoria() == CategoriaDano.FISICO) ? base.ataque() : base.ataqueEspecial();
        double maxAtk = Math.max(1, Math.max(base.ataque(), base.ataqueEspecial()));
        double fatorPp = 0.7 + 0.3 * (Math.min(g.ppMaximo(), 20) / 20.0);
        
        return g.poder() * (g.precisao() / 100.0) * stab * (aCat / maxAtk) * fatorPp;
    }
}