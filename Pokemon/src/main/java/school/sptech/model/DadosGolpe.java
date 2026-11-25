package school.sptech.model;

public record DadosGolpe(
        String nome,
        Tipo tipo,
        int poder,
        int precisao,
        int ppMaximo,
        CategoriaDano categoria
) {
}