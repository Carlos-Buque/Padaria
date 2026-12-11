package Padaria.src;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Movimentacao {
    private static int contadorId = 1;

    public enum Tipo { ENTRADA, SAIDA, DEVOLUCAO, AJUSTE, VENDA }

    private int id;
    private Tipo tipo;
    private Pao pao;
    private int quantidade;
    private String descricao;
    private double valorTotal;
    private boolean revendedor;
    private LocalDateTime dataHora;

    public Movimentacao(Tipo tipo, Pao pao, int quantidade, String descricao, boolean revendedor) {
        this.id = contadorId++;
        this.tipo = tipo;
        this.pao = pao;
        this.quantidade = quantidade;
        this.descricao = descricao;
        this.revendedor = revendedor;
        this.dataHora = LocalDateTime.now();
        this.valorTotal = pao.calcularPrecoVenda(revendedor) * quantidade;
    }

    public static void resetContador() { contadorId = 1; }

    public static void definirProximoId(int proximo) { contadorId = proximo; }

    /** id;tipo;paoId;qtd;desc;rev;valor;dataHora */
    public String paraLinhaArquivo() {
        return String.join(";",
                String.valueOf(id),
                tipo.name(),
                String.valueOf(pao.getId()),
                String.valueOf(quantidade),
                descricao.replace(";", ","),
                String.valueOf(revendedor),
                String.format("%.2f", valorTotal),
                dataHora.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        );
    }

    public static Movimentacao fromLinhaArquivo(String linha, Pao pao) {
        String[] p = linha.split(";", -1);
        int id = Integer.parseInt(p[0]);
        Tipo tipo = Tipo.valueOf(p[1]);
        int qtd = Integer.parseInt(p[3]);
        String desc = p[4];
        boolean rev = Boolean.parseBoolean(p[5]);
        double valor = Double.parseDouble(p[6]);
        LocalDateTime dt = LocalDateTime.parse(p[7]);
        Movimentacao m = new Movimentacao(id, tipo, pao, qtd, desc, rev, valor, dt);
        if (id >= contadorId) contadorId = id + 1;
        return m;
    }

    private Movimentacao(int id, Tipo tipo, Pao pao, int quantidade, String descricao,
                         boolean revendedor, double valorTotal, LocalDateTime dataHora) {
        this.id = id;
        this.tipo = tipo;
        this.pao = pao;
        this.quantidade = quantidade;
        this.descricao = descricao;
        this.revendedor = revendedor;
        this.valorTotal = valorTotal;
        this.dataHora = dataHora;
    }

    public int getId() { return id; }
    public Tipo getTipo() { return tipo; }
    public Pao getPao() { return pao; }
    public int getQuantidade() { return quantidade; }
    public String getDescricao() { return descricao; }
    public double getValorTotal() { return valorTotal; }
    public boolean isRevendedor() { return revendedor; }
    public LocalDateTime getDataHora() { return dataHora; }

    public String getDataHoraFormatada() {
        return dataHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | Qtd: %d | %.2fMT | %s",
                id, getDataHoraFormatada(), tipo, quantidade, valorTotal, descricao);
    }
}
