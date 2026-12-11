package Padaria.src;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class VendaCliente {
    private static int contadorId = 1;

    public enum Estado { PENDENTE, CONCLUIDA, CANCELADA }

    private int id;
    private String senha;
    private String nomeCliente;
    private String contacto;
    private boolean revendedor;
    private Apresentacao apresentacao;
    private TipoFarinha tipoFarinha;
    private Pao pao;
    private int quantidade;
    private double valorUnitario;
    private double valorTotal;
    private Estado estado;
    private LocalDateTime dataRegisto;

    public VendaCliente(String senha, String nomeCliente, String contacto, boolean revendedor,
                        Apresentacao apresentacao, TipoFarinha tipoFarinha, Pao pao, int quantidade) {
        this.id = contadorId++;
        this.senha = senha;
        this.nomeCliente = nomeCliente;
        this.contacto = contacto;
        this.revendedor = revendedor;
        this.apresentacao = apresentacao;
        this.tipoFarinha = tipoFarinha;
        this.pao = pao;
        this.quantidade = quantidade;
        this.valorUnitario = pao.calcularPrecoVenda(revendedor);
        this.valorTotal = valorUnitario * quantidade;
        this.estado = Estado.PENDENTE;
        this.dataRegisto = LocalDateTime.now();
    }

    /** Reconstrói venda a partir de ficheiro (fila pendente). */
    public VendaCliente(int id, String senha, String nomeCliente, String contacto, boolean revendedor,
                        Apresentacao apresentacao, TipoFarinha tipoFarinha, Pao pao, int quantidade,
                        double valorUnitario, double valorTotal, Estado estado, LocalDateTime dataRegisto) {
        this.id = id;
        this.senha = senha;
        this.nomeCliente = nomeCliente;
        this.contacto = contacto;
        this.revendedor = revendedor;
        this.apresentacao = apresentacao;
        this.tipoFarinha = tipoFarinha;
        this.pao = pao;
        this.quantidade = quantidade;
        this.valorUnitario = valorUnitario;
        this.valorTotal = valorTotal;
        this.estado = estado;
        this.dataRegisto = dataRegisto;
        if (id >= contadorId) contadorId = id + 1;
    }

    public static void definirProximoId(int proximo) {
        contadorId = proximo;
    }

    public static int getProximoId() {
        return contadorId;
    }

    public String paraLinhaFila() {
        return String.join(";",
                String.valueOf(id),
                senha,
                nomeCliente.replace(";", ","),
                contacto,
                String.valueOf(revendedor),
                tipoFarinha.name(),
                apresentacao.name(),
                String.valueOf(pao.getId()),
                String.valueOf(quantidade),
                String.format("%.2f", valorUnitario),
                String.format("%.2f", valorTotal),
                estado.name(),
                dataRegisto.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        );
    }

    public String paraLinhaHistorico() {
        return String.join(";",
                String.valueOf(id),
                dataRegisto.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                senha,
                nomeCliente.replace(";", ","),
                contacto,
                String.valueOf(revendedor),
                tipoFarinha.name(),
                apresentacao.name(),
                String.valueOf(pao.getId()),
                pao.getNome().replace(";", ","),
                String.valueOf(quantidade),
                String.format("%.2f", valorTotal),
                estado.name()
        );
    }

    public int getId() { return id; }
    public String getSenha() { return senha; }
    public String getNomeCliente() { return nomeCliente; }
    public String getContacto() { return contacto; }
    public boolean isRevendedor() { return revendedor; }
    public Apresentacao getApresentacao() { return apresentacao; }
    public TipoFarinha getTipoFarinha() { return tipoFarinha; }
    public Pao getPao() { return pao; }
    public int getQuantidade() { return quantidade; }
    public double getValorUnitario() { return valorUnitario; }
    public double getValorTotal() { return valorTotal; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public LocalDateTime getDataRegisto() { return dataRegisto; }

    public String getDataRegistoFormatada() {
        return dataRegisto.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
