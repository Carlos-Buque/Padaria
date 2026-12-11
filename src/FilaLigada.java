package Padaria.src;

import java.util.ArrayList;
import java.util.List;

public class FilaLigada<T> implements IFilaLigada<T> {
    private No<T> cabeca;
    private No<T> cauda;
    private int tamanho;

    public FilaLigada() {
        cabeca = null;
        cauda = null;
        tamanho = 0;
    }

    @Override
    public void enfileirar(T dado) {
        No<T> novoNo = new No<>(dado);
        if (estaVazia()) {
            cabeca = novoNo;
            cauda = novoNo;
        } else {
            cauda.setProximo(novoNo);
            cauda = novoNo;
        }
        tamanho++;
    }

    @Override
    public T desenfileirar() {
        if (estaVazia()) throw new RuntimeException("Fila vazia!");
        T dado = cabeca.getDado();
        cabeca = cabeca.getProximo();
        if (cabeca == null) cauda = null;
        tamanho--;
        return dado;
    }

    @Override
    public T frente() {
        if (estaVazia()) throw new RuntimeException("Fila vazia!");
        return cabeca.getDado();
    }

    @Override
    public boolean estaVazia() {
        return tamanho == 0;
    }

    @Override
    public int tamanho() {
        return tamanho;
    }

    @Override
    public void limpar() {
        cabeca = null;
        cauda = null;
        tamanho = 0;
    }

    public List<T> paraLista() {
        List<T> lista = new ArrayList<>();
        No<T> atual = cabeca;
        while (atual != null) {
            lista.add(atual.getDado());
            atual = atual.getProximo();
        }
        return lista;
    }

    public void remover(T dado) {
        if (estaVazia()) return;
        if (cabeca.getDado().equals(dado)) {
            desenfileirar();
            return;
        }
        No<T> atual = cabeca;
        while (atual.getProximo() != null) {
            if (atual.getProximo().getDado().equals(dado)) {
                if (atual.getProximo() == cauda) cauda = atual;
                atual.setProximo(atual.getProximo().getProximo());
                tamanho--;
                return;
            }
            atual = atual.getProximo();
        }
    }
}
