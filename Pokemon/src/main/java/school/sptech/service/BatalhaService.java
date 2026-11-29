package school.sptech.service;

import school.sptech.model.*;
import school.sptech.repository.TreinadorRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BatalhaService {
    private final DanoService danoService;
    private final TreinadorRepository repository;
    private final Random random;
    
    public BatalhaService(DanoService danoService, TreinadorRepository repository, Random random) {
        this.danoService = danoService;
        this.repository = repository;
        this.random = random;
    }
    
    public ResultadoTurno executarTurno(Batalha batalha, Ataque ataqueJogador) {
        List<String> msgs = new ArrayList<>();
        Pokemon pJog = batalha.getAtivoJogador();
        Pokemon pAdv = batalha.getAtivoAdversario();
        Ataque ataqueAdv = escolherAtaqueNpc(batalha.getAdversario(), pAdv);
        
        boolean jogadorPrimeiro = pJog.getAtributos().velocidade() > pAdv.getAtributos().velocidade() ||
                (pJog.getAtributos().velocidade() == pAdv.getAtributos().velocidade() && random.nextBoolean());
        
        if (jogadorPrimeiro) {
            executarAtaque(pJog, pAdv, ataqueJogador, msgs);
            if (!pAdv.estaDesmaiado()) {
                executarAtaque(pAdv, pJog, ataqueAdv, msgs);
            }
        } else {
            executarAtaque(pAdv, pJog, ataqueAdv, msgs);
            if (!pJog.estaDesmaiado()) {
                executarAtaque(pJog, pAdv, ataqueJogador, msgs);
            }
        }
        
        verificarSubstituicoes(batalha, msgs);
        return new ResultadoTurno(msgs, batalha.getStatus());
    }
    
    private void executarAtaque(Pokemon atacante, Pokemon defensor, Ataque ataque, List<String> msgs) {
        DadosGolpe golpe = ataque.getDados();
        ataque.consumirPp();
        msgs.add(atacante.getEspecie().nome() + " usou " + golpe.nome() + "!");
        
        int sorteio = random.nextInt(100) + 1;
        if (sorteio > golpe.precisao()) {
            msgs.add("O ataque errou!");
            return;
        }
        
        DanoService.ResultadoDano res = danoService.calcularDano(atacante, defensor, golpe);
        if (res.efetividade() == 0.0) {
            msgs.add("O ataque não afetou o adversário!");
            return;
        }
        
        defensor.receberDano(res.dano());
        if (res.efetividade() >= 2.0) msgs.add("É super efetivo!");
        else if (res.efetividade() < 1.0) msgs.add("Não é muito efetivo...");
        
        msgs.add(defensor.getEspecie().nome() + " sofreu " + res.dano() + " de dano.");
    }
    
    private void verificarSubstituicoes(Batalha batalha, List<String> msgs) {
        if (batalha.getAtivoAdversario().estaDesmaiado()) {
            msgs.add(batalha.getAtivoAdversario().getEspecie().nome() + " desmaiou!");
            Pokemon proximo = batalha.getAdversario().getProximoDisponivel();
            if (proximo != null) {
                batalha.setAtivoAdversario(proximo);
                msgs.add(batalha.getAdversario().getNome() + " enviou " + proximo.getEspecie().nome() + "!");
            } else {
                batalha.setStatus(StatusBatalha.VITORIA);
                batalha.getJogador().registrarVitoria();
                repository.atualizarPlacar(batalha.getJogador());
                msgs.add("Você venceu a batalha!");
                return;
            }
        }
        
        if (batalha.getAtivoJogador().estaDesmaiado()) {
            msgs.add(batalha.getAtivoJogador().getEspecie().nome() + " desmaiou!");
            Pokemon proximo = batalha.getJogador().getProximoDisponivel();
            if (proximo != null) {
                batalha.setAtivoJogador(proximo);
                msgs.add("Vai, " + proximo.getEspecie().nome() + "!");
            } else {
                batalha.setStatus(StatusBatalha.DERROTA);
                batalha.getJogador().registrarDerrota();
                repository.atualizarPlacar(batalha.getJogador());
                msgs.add("Você foi derrotado...");
            }
        }
    }
    
    private Ataque escolherAtaqueNpc(TreinadorNPC npc, Pokemon pAdv) {
        List<Ataque> comPp = pAdv.getAtaques().stream().filter(Ataque::temPp).toList();
        if (comPp.isEmpty()) {
            return new Ataque(new DadosGolpe("struggle", Tipo.NORMAL, 50, 100, 1, CategoriaDano.FISICO));
        }
        if (npc.getEstrategia() == Estrategia.MAIOR_DANO) {
            return comPp.stream()
                    .max((a, b) -> Integer.compare(a.getDados().poder(), b.getDados().poder()))
                    .orElse(comPp.get(0));
        }
        return comPp.get(random.nextInt(comPp.size()));
    }
}
