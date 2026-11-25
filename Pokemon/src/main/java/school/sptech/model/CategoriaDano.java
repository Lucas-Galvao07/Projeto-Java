package school.sptech.model;

public enum CategoriaDano {
    FISICO, ESPECIAL;
    
    public static CategoriaDano fromApi(String nomeApi) {
        return "physical".equalsIgnoreCase(nomeApi) ? FISICO : ESPECIAL;
    }
}