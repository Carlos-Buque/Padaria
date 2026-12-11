package Padaria.src;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Fornecedor {
    private static int contadorId = 1;

    private int id;
    private String nome;
    private String contato;
    private String endereco;
    private String condicoesPagamento;
    private String materiaisForneced;
    private LocalDateTime dataCadastro;
    private List<String> historicoCompras;

    public Fornecedor(String nome, String contato, String endereco,
                      String condicoesPagamento, String materiaisForneced) {
        this.id = contadorId++;
        this.nome = nome;
        this.contato = contato;
        this.endereco = endereco;
        this.condicoesPagamento = condicoesPagamento;
        this.materiaisForneced = materiaisForneced;
        this.dataCadastro = LocalDateTime.now();
        this.historicoCompras = new ArrayList<>();
    }

    public void adicionarCompra(String descricao) {
        String entrada = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                + " - " + descricao;
        historicoCompras.add(entrada);
    }

    public static void resetContador() { contadorId = 1; }

    // Getters e Setters
    public int getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getContato() { return contato; }
    public void setContato(String contato) { this.contato = contato; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public String getCondicoesPagamento() { return condicoesPagamento; }
    public void setCondicoesPagamento(String c) { this.condicoesPagamento = c; }
    public String getMateriaisForneced() { return materiaisForneced; }
    public void setMateriaisForneced(String m) { this.materiaisForneced = m; }
    public LocalDateTime getDataCadastro() { return dataCadastro; }
    public List<String> getHistoricoCompras() { return historicoCompras; }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | %s", id, nome, contato, materiaisForneced);
    }
}
