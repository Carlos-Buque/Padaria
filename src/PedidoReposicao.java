package Padaria.src;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PedidoReposicao {
    private static int contadorId = 1;

    public enum Status { PENDENTE, APROVADO, ENTREGUE, CANCELADO }

    private int id;
    private Pao pao;
    private Fornecedor fornecedor;
    private int quantidadeSolicitada;
    private Status status;
    private String observacoes;
    private LocalDateTime dataPedido;

    public PedidoReposicao(Pao pao, Fornecedor fornecedor, int quantidadeSolicitada, String observacoes) {
        this.id = contadorId++;
        this.pao = pao;
        this.fornecedor = fornecedor;
        this.quantidadeSolicitada = quantidadeSolicitada;
        this.observacoes = observacoes;
        this.status = Status.PENDENTE;
        this.dataPedido = LocalDateTime.now();
    }

    public static void resetContador() { contadorId = 1; }

    public static void definirProximoId(int proximo) { contadorId = proximo; }

    public String paraLinhaHistorico() {
        return String.join(";",
                String.valueOf(id),
                dataPedido.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                String.valueOf(pao.getId()),
                pao.getNome().replace(";", ","),
                String.valueOf(fornecedor.getId()),
                fornecedor.getNome().replace(";", ","),
                String.valueOf(quantidadeSolicitada),
                status.name(),
                observacoes != null ? observacoes.replace(";", ",") : ""
        );
    }

    public int getId() { return id; }
    public Pao getPao() { return pao; }
    public Fornecedor getFornecedor() { return fornecedor; }
    public int getQuantidadeSolicitada() { return quantidadeSolicitada; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getObservacoes() { return observacoes; }
    public LocalDateTime getDataPedido() { return dataPedido; }

    public String getDataPedidoFormatada() {
        return dataPedido.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | Qtd: %d | Status: %s",
                id, getDataPedidoFormatada(), pao.getNome(), quantidadeSolicitada, status);
    }
}
