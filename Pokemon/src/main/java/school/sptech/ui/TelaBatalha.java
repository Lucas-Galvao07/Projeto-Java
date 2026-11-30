package school.sptech.ui;

import school.sptech.model.*;
import school.sptech.service.BatalhaService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TelaBatalha extends JFrame {
    private final Batalha batalha;
    private final BatalhaService batalhaService;
    
    private final JLabel lblNomeAdversario = new JLabel();
    private final JProgressBar barHpAdversario = new JProgressBar();
    private final JLabel lblNomeJogador = new JLabel();
    private final JProgressBar barHpJogador = new JProgressBar();
    
    private final JTextArea txtLog = new JTextArea(10, 40);
    private final JButton[] botoesAtaque = new JButton[4];
    
    public TelaBatalha(Batalha batalha, BatalhaService batalhaService) {
        this.batalha = batalha;
        this.batalhaService = batalhaService;
        
        setTitle("Simulador de Batalhas Pokémon");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(620, 460);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        
        // Painel superior: status dos dois Pokémon
        JPanel painelStatus = new JPanel(new GridLayout(1, 2, 15, 10));
        painelStatus.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        
        painelStatus.add(criarPainelPokemon("Seu Pokémon", lblNomeJogador, barHpJogador));
        painelStatus.add(criarPainelPokemon(batalha.getAdversario().getNome(), lblNomeAdversario, barHpAdversario));
        
        // Painel central: log da batalha
        txtLog.setEditable(false);
        txtLog.setLineWrap(true);
        txtLog.setWrapStyleWord(true);
        JScrollPane scrollLog = new JScrollPane(txtLog);
        scrollLog.setBorder(BorderFactory.createTitledBorder("Log da Batalha"));
        
        // Painel inferior: 4 botões de ataque
        JPanel painelAtaques = new JPanel(new GridLayout(2, 2, 8, 8));
        painelAtaques.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
        for (int i = 0; i < 4; i++) {
            final int indice = i;
            botoesAtaque[i] = new JButton();
            botoesAtaque[i].setFocusPainted(false);
            botoesAtaque[i].addActionListener(e -> executarJogada(indice));
            painelAtaques.add(botoesAtaque[i]);
        }
        
        add(painelStatus, BorderLayout.NORTH);
        add(scrollLog, BorderLayout.CENTER);
        add(painelAtaques, BorderLayout.SOUTH);
        
        txtLog.append(batalha.getAdversario().getNome() + ": \"" + batalha.getAdversario().getFraseDesafio() + "\"\n");
        atualizarTela();
    }
    
    private JPanel criarPainelPokemon(String titulo, JLabel lblNome, JProgressBar barHp) {
        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createTitledBorder(titulo));
        lblNome.setFont(new Font("SansSerif", Font.BOLD, 14));
        barHp.setStringPainted(true);
        painel.add(lblNome, BorderLayout.NORTH);
        painel.add(barHp, BorderLayout.CENTER);
        return painel;
    }
    
    private void executarJogada(int indiceAtaque) {
        Pokemon ativo = batalha.getAtivoJogador();
        List<Ataque> ataques = ativo.getAtaques();
        
        if (indiceAtaque >= ataques.size()) return;
        
        Ataque escolhido = ataques.get(indiceAtaque);
        ResultadoTurno resultado = batalhaService.executarTurno(batalha, escolhido);
        
        for (String msg : resultado.mensagens()) {
            txtLog.append(msg + "\n");
        }
        txtLog.append("--------------------------------------------------\n");
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
        
        atualizarTela();
        
        if (resultado.status() != StatusBatalha.EM_ANDAMENTO) {
            String fim = (resultado.status() == StatusBatalha.VITORIA)
                    ? "Você venceu a batalha!"
                    : "Você foi derrotado...";
            JOptionPane.showMessageDialog(this, fim, "Fim de Jogo", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void atualizarTela() {
        Pokemon pj = batalha.getAtivoJogador();
        Pokemon pa = batalha.getAtivoAdversario();
        
        lblNomeJogador.setText(pj.getEspecie().nome().toUpperCase());
        barHpJogador.setMaximum(pj.getHpMaximo());
        barHpJogador.setValue(pj.getHpAtual());
        barHpJogador.setString(pj.getHpAtual() + " / " + pj.getHpMaximo() + " HP");
        
        lblNomeAdversario.setText(pa.getEspecie().nome().toUpperCase());
        barHpAdversario.setMaximum(pa.getHpMaximo());
        barHpAdversario.setValue(pa.getHpAtual());
        barHpAdversario.setString(pa.getHpAtual() + " / " + pa.getHpMaximo() + " HP");
        
        List<Ataque> ataques = pj.getAtaques();
        boolean emAndamento = batalha.getStatus() == StatusBatalha.EM_ANDAMENTO;
        
        for (int i = 0; i < 4; i++) {
            JButton btn = botoesAtaque[i];
            if (i < ataques.size()) {
                Ataque a = ataques.get(i);
                btn.setText(String.format("<html><center><b>%s</b><br>%s | PP: %d/%d</center></html>",
                        a.getDados().nome(),
                        a.getDados().tipo().name(),
                        a.getPpAtual(),
                        a.getDados().ppMaximo()));
                btn.setEnabled(emAndamento && a.temPp());
            } else {
                btn.setText("-");
                btn.setEnabled(false);
            }
        }
    }
}