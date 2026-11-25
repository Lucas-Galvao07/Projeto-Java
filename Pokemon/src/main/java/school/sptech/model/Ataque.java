package school.sptech.model;

public class Ataque {
    private final DadosGolpe dados;
    private int ppAtual;
    
    public Ataque(DadosGolpe dados) {
        this.dados = dados;
        this.ppAtual = dados.ppMaximo();
    }
    
    public boolean temPp() {
        return ppAtual > 0;
    }
    
    public void consumirPp() {
        if (ppAtual > 0) {
            ppAtual--;
        }
    }
    
    public DadosGolpe getDados() {
        return dados;
    }
    
    public int getPpAtual() {
        return ppAtual;
    }
}