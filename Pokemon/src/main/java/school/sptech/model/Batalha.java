package school.sptech.model;

public class Batalha {
    private final Jogador jogador;
    private final TreinadorNPC adversario;
    private Pokemon ativoJogador;
    private Pokemon ativoAdversario;
    private StatusBatalha status;
    
    public Batalha(Jogador jogador, TreinadorNPC adversario) {
        this.jogador = jogador;
        this.adversario = adversario;
        this.ativoJogador = jogador.getProximoDisponivel();
        this.ativoAdversario = adversario.getProximoDisponivel();
        this.status = StatusBatalha.EM_ANDAMENTO;
    }
    
    public Jogador getJogador() { return jogador; }
    public TreinadorNPC getAdversario() { return adversario; }
    public Pokemon getAtivoJogador() { return ativoJogador; }
    public void setAtivoJogador(Pokemon ativoJogador) { this.ativoJogador = ativoJogador; }
    public Pokemon getAtivoAdversario() { return ativoAdversario; }
    public void setAtivoAdversario(Pokemon ativoAdversario) { this.ativoAdversario = ativoAdversario; }
    public StatusBatalha getStatus() { return status; }
    public void setStatus(StatusBatalha status) { this.status = status; }
}