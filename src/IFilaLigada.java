package Padaria.src;

public interface IFilaLigada<T> {
    void enfileirar(T dado);
    T desenfileirar();
    T frente();
    boolean estaVazia();
    int tamanho();
    void limpar();
}
