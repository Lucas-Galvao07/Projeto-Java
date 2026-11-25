package school.sptech.model;

import java.util.ArrayList;
import java.util.List;

public class Pokemon {
    private final EspeciePokemon especie;
    private final Atributos atributosNivel50;
    private final List<Ataque> ataques;
    private int hpAtual;
    
    public Pokemon(EspeciePokemon especie, List<DadosGolpe> golpesSelecionados) {
        this.especie = especie;
        Atributos base = especie.atributosBase();
        this.atributosNivel50 = new Atributos(
                base.hp() + 60,
                base.ataque() + 5,
                base.defesa() + 5,
                base.ataqueEspecial() + 5,
                base.defesaEspecial() + 5,
                base.velocidade() + 5
        );
        this.hpAtual = this.atributosNivel50.hp();
        this.ataques = new ArrayList<>();
        for (DadosGolpe g : golpesSelecionados) {
            this.ataques.add(new Ataque(g));
        }
    }
    
    public void receberDano(int dano) {
        this.hpAtual = Math.max(0, this.hpAtual - dano);
    }
    
    public boolean estaDesmaiado() {
        return hpAtual <= 0;
    }
    
    public boolean temPpDisponivel() {
        return ataques.stream().anyMatch(Ataque::temPp);
    }
    
    public EspeciePokemon getEspecie() {
        return especie;
    }
    
    public Atributos getAtributos() {
        return atributosNivel50;
    }
    
    public List<Ataque> getAtaques() {
        return ataques;
    }
    
    public int getHpAtual() {
        return hpAtual;
    }
    
    public int getHpMaximo() {
        return atributosNivel50.hp();
    }
}