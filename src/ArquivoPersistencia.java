package Padaria.src;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class ArquivoPersistencia {

    public static final String DIR_DADOS = "dados";
    public static final String FICHEIRO_PAES = DIR_DADOS + "/paes.txt";
    public static final String FICHEIRO_VENDAS = DIR_DADOS + "/historico_vendas.txt";
    public static final String FICHEIRO_REPOSICAO = DIR_DADOS + "/historico_reposicao.txt";
    public static final String FICHEIRO_MOVIMENTACOES = DIR_DADOS + "/historico_movimentacoes.txt";
    public static final String FICHEIRO_FILA_VENDAS = DIR_DADOS + "/fila_vendas_pendentes.txt";

    private ArquivoPersistencia() {}

    public static void garantirDiretorio() {
        try {
            Files.createDirectories(Paths.get(DIR_DADOS));
        } catch (IOException e) {
            System.err.println("Erro ao criar pasta dados: " + e.getMessage());
        }
    }

    public static List<String> lerLinhas(String caminho) {
        garantirDiretorio();
        Path path = Paths.get(caminho);
        if (!Files.exists(path)) return new ArrayList<>();
        try {
            return Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Erro ao ler " + caminho + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static void escreverLinhas(String caminho, List<String> linhas) {
        garantirDiretorio();
        try {
            Files.write(Paths.get(caminho), linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Erro ao gravar " + caminho + ": " + e.getMessage());
        }
    }

    public static void acrescentarLinha(String caminho, String linha) {
        garantirDiretorio();
        try {
            Files.write(Paths.get(caminho), (linha + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Erro ao acrescentar em " + caminho + ": " + e.getMessage());
        }
    }

    public static void exportarRelatorio(String nomeFicheiro, String conteudo) {
        garantirDiretorio();
        String caminho = DIR_DADOS + "/relatorios/" + nomeFicheiro;
        try {
            Path dir = Paths.get(DIR_DADOS, "relatorios");
            Files.createDirectories(dir);
            Files.write(Paths.get(caminho), conteudo.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.err.println("Erro ao exportar relatório: " + e.getMessage());
        }
    }

    public static String caminhoRelatorioExportado(String nomeFicheiro) {
        return Paths.get(DIR_DADOS, "relatorios", nomeFicheiro).toAbsolutePath().toString();
    }
}
