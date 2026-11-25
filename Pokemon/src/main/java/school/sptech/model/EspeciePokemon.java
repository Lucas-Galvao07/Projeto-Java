package school.sptech.model;

import java.util.List;

public record EspeciePokemon(
        int idApi,
        String nome,
        Tipo tipoPrimario,
        Tipo tipoSecundario,
        Atributos atributosBase,
        String spriteFrente,
        String spriteCostas,
        List<String> golpesCandidatos
) {
    public boolean possuiTipo(Tipo tipo) {
        return tipoPrimario == tipo || tipoSecundario == tipo;
    }
}