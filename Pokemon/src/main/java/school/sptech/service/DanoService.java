package school.sptech.service;

import school.sptech.model.*;

import java.util.Random;

public class DanoService {
    private final TabelaTipos tabelaTipos;
    private final Random random;
    
    public DanoService(TabelaTipos tabelaTipos, Random random) {
        this.tabelaTipos = tabelaTipos;
        this.random = random;
    }
    
    public record ResultadoDano(int dano, double efetividade) {}
    
    public ResultadoDano calcularDano(Pokemon atacante, Pokemon defensor, DadosGolpe golpe) {
        if ("struggle".equalsIgnoreCase(golpe.nome())) {
            int atk = atacante.getAtributos().ataque();
            int def = defensor.getAtributos().defesa();
            int dano = (int) Math.floor(((22.0 * 50 * atk / def) / 50.0) + 2);
            return new ResultadoDano(Math.max(1, dano), 1.0);
        }
        
        double efetividade = tabelaTipos.calcularMultiplicador(
                golpe.tipo(),
                defensor.getEspecie().tipoPrimario(),
                defensor.getEspecie().tipoSecundario()
        );
        
        if (efetividade == 0.0) {
            return new ResultadoDano(0, 0.0);
        }
        
        int atk = (golpe.categoria() == CategoriaDano.FISICO)
                ? atacante.getAtributos().ataque()
                : atacante.getAtributos().ataqueEspecial();
        int def = (golpe.categoria() == CategoriaDano.FISICO)
                ? defensor.getAtributos().defesa()
                : defensor.getAtributos().defesaEspecial();
        
        double stab = atacante.getEspecie().possuiTipo(golpe.tipo()) ? 1.5 : 1.0;
        double aleatorio = 0.85 + (0.15 * random.nextDouble());
        
        double base = ((22.0 * golpe.poder() * atk / def) / 50.0) + 2.0;
        int danoFinal = (int) Math.floor(base * stab * efetividade * aleatorio);
        
        return new ResultadoDano(Math.max(1, danoFinal), efetividade);
    }
}