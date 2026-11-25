package school.sptech.model;

public enum Tipo {
    NORMAL, FOGO, AGUA, GRAMA, ELETRICO, GELO,
    LUTADOR, VENENO, TERRA, VOADOR, PSIQUICO, INSETO,
    PEDRA, FANTASMA, DRAGAO, SOMBRIO, ACO, FADA;
    
    public static Tipo fromApi(String nomeApi) {
        return switch (nomeApi.toLowerCase()) {
            case "normal" -> NORMAL;
            case "fire" -> FOGO;
            case "water" -> AGUA;
            case "grass" -> GRAMA;
            case "electric" -> ELETRICO;
            case "ice" -> GELO;
            case "fighting" -> LUTADOR;
            case "poison" -> VENENO;
            case "ground" -> TERRA;
            case "flying" -> VOADOR;
            case "psychic" -> PSIQUICO;
            case "bug" -> INSETO;
            case "rock" -> PEDRA;
            case "ghost" -> FANTASMA;
            case "dragon" -> DRAGAO;
            case "dark" -> SOMBRIO;
            case "steel" -> ACO;
            case "fairy" -> FADA;
            default -> NORMAL;
        };
    }
}