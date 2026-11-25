package school.sptech.model;

public class Jogador extends Treinador {
    private int vitorias;
    private int derrotas;
    
    public Jogador(int id, String nome, int vitorias, int derrotas) {
        super(id, nome);
        this.vitorias = vitorias;
        this.derrotas = derrotas;
    }
    
    public void registrarVitoria() { this.vitorias++; }
    public void registrarDerrota() { this.derrotas++; }
    
    @Override
    public String getResumo() {
        return String.format("%s (Jogador) - %dV / %dD", getNome(), vitorias, derrotas);
    }
    
    public int getVitorias() { return vitorias; }
    public int getDerrotas() { return derrotas; }
}