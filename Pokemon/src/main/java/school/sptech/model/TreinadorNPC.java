package school.sptech.model;

public class TreinadorNPC extends Treinador {
    private final String fraseDesafio;
    private final Tipo especialidade;
    private final Estrategia estrategia;
    
    public TreinadorNPC(int id, String nome, String fraseDesafio, Tipo especialidade, Estrategia estrategia) {
        super(id, nome);
        this.fraseDesafio = fraseDesafio;
        this.especialidade = especialidade;
        this.estrategia = estrategia;
    }
    
    @Override
    public String getResumo() {
        String esp = (especialidade != null) ? especialidade.name() : "Variado";
        return String.format("%s (NPC - %s | %s)", getNome(), esp, estrategia.name());
    }
    
    public String getFraseDesafio() {
        return fraseDesafio;
    }
    
    public Tipo getEspecialidade() {
        return especialidade;
    }
    
    public Estrategia getEstrategia() {
        return estrategia;
    }
}