package Padaria.src;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Pao {
    private static int contadorId = 1;

    private int id;
    private String nome;
    private double massa;
    private Apresentacao apresentacao;
    private TipoFarinha tipoFarinha;
    private int quantidade;
    private int quantidadeMinima;
    private double precoUnitario;
    private LocalDateTime dataCadastro;
    private int fornada;

    /** Formato ficheiro: Farinha;Forma;massa;id;nome;qtd;minimo;fornada */
    public static Pao fromLinhaArquivo(String linha) {
        String[] p = linha.split(";", -1);
        if (p.length < 8) throw new IllegalArgumentException("Linha inválida: " + linha);
        TipoFarinha farinha = TipoFarinha.valueOf(p[0].trim().toUpperCase());
        Apresentacao ap = parseApresentacao(p[1].trim());
        double massa = Double.parseDouble(p[2].trim());
        int id = Integer.parseInt(p[3].trim());
        String nome = p[4].trim();
        int qtd = Integer.parseInt(p[5].trim());
        int min = Integer.parseInt(p[6].trim());
        int fornada = Integer.parseInt(p[7].trim());
        Pao pao = new Pao(id, nome, massa, ap, farinha, qtd, min, fornada);
        if (id >= contadorId) contadorId = id + 1;
        return pao;
    }

    private static Apresentacao parseApresentacao(String valor) {
        if (valor.equalsIgnoreCase("Forma") || valor.equalsIgnoreCase("DE_FORMA")) {
            return Apresentacao.DE_FORMA;
        }
        return Apresentacao.NORMAL;
    }

    public String paraLinhaArquivo() {
        String forma = apresentacao == Apresentacao.DE_FORMA ? "Forma" : "Normal";
        return String.join(";",
                tipoFarinha.name(),
                forma,
                String.valueOf(massa),
                String.valueOf(id),
                nome.replace(";", ","),
                String.valueOf(quantidade),
                String.valueOf(quantidadeMinima),
                String.valueOf(fornada)
        );
    }

    public Pao(String nome, double massa, Apresentacao apresentacao,
               TipoFarinha tipoFarinha, int quantidade, int quantidadeMinima, int fornada) {
        this.id = contadorId++;
        this.nome = nome;
        this.massa = massa;
        this.apresentacao = apresentacao;
        this.tipoFarinha = tipoFarinha;
        this.quantidade = quantidade;
        this.quantidadeMinima = quantidadeMinima;
        this.fornada = fornada;
        this.dataCadastro = LocalDateTime.now();
        calcularPreco();
    }

    private Pao(int id, String nome, double massa, Apresentacao apresentacao,
                TipoFarinha tipoFarinha, int quantidade, int quantidadeMinima, int fornada) {
        this.id = id;
        this.nome = nome;
        this.massa = massa;
        this.apresentacao = apresentacao;
        this.tipoFarinha = tipoFarinha;
        this.quantidade = quantidade;
        this.quantidadeMinima = quantidadeMinima;
        this.fornada = fornada;
        this.dataCadastro = LocalDateTime.now();
        calcularPreco();
    }

    public static void definirProximoId(int proximo) {
        contadorId = proximo;
    }

    public void calcularPreco() {
        double base = 12.00;
        if (apresentacao == Apresentacao.DE_FORMA) base += 2.00;
        if (tipoFarinha == TipoFarinha.CASTANHA) base += 1.50;
        base += (massa - 0.1) * 5;
        this.precoUnitario = Math.max(base, 12.00);
    }

    public double calcularPrecoVenda(boolean revendedor) {
        if (revendedor && apresentacao == Apresentacao.NORMAL) {
            return 11.00;
        }
        return precoUnitario;
    }

    public boolean abaixoDoMinimo() {
        return quantidade <= quantidadeMinima;
    }

    public static void resetContador() { contadorId = 1; }

    // Getters e Setters
    public int getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public double getMassa() { return massa; }
    public void setMassa(double massa) { this.massa = massa; calcularPreco(); }
    public Apresentacao getApresentacao() { return apresentacao; }
    public void setApresentacao(Apresentacao apresentacao) { this.apresentacao = apresentacao; calcularPreco(); }
    public TipoFarinha getTipoFarinha() { return tipoFarinha; }
    public void setTipoFarinha(TipoFarinha tipoFarinha) { this.tipoFarinha = tipoFarinha; calcularPreco(); }
    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
    public int getQuantidadeMinima() { return quantidadeMinima; }
    public void setQuantidadeMinima(int quantidadeMinima) { this.quantidadeMinima = quantidadeMinima; }
    public double getPrecoUnitario() { return precoUnitario; }
    public int getFornada() { return fornada; }
    public void setFornada(int fornada) { this.fornada = fornada; }
    public LocalDateTime getDataCadastro() { return dataCadastro; }

    public String getDataCadastroFormatada() {
        return dataCadastro.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    @Override
    public String toString() {
        return String.format("[%d] %s - %s/%s - %.2fKg - %d unid. - %.2fMT",
                id, nome, apresentacao, tipoFarinha, massa, quantidade, precoUnitario);
    }
}
