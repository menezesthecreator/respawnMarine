package br.com.respawnmarine.estrutura;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

/**
 * Fila (FIFO) implementada à mão com lista encadeada: o primeiro a entrar é o primeiro a sair.
 * Não usa java.util.Queue de propósito: a estrutura é o objetivo da disciplina.
 * Aqui ela organiza a fila de análise manual das fotos de confirmação (RF07).
 */
public class FilaEncadeada<T> {

    private static class No<T> {
        final T valor;
        No<T> proximo;
        No(T valor) { this.valor = valor; }
    }

    private No<T> inicio;   // quem sai primeiro
    private No<T> fim;      // quem entrou por último
    private int tamanho;

    /** Create: coloca no fim da fila. */
    public void enfileirar(T valor) {
        No<T> novo = new No<>(valor);
        if (estaVazia()) inicio = novo;
        else fim.proximo = novo;
        fim = novo;
        tamanho++;
    }

    /** Delete: tira e devolve o primeiro da fila. */
    public T desenfileirar() {
        if (estaVazia()) throw new NoSuchElementException("A fila está vazia");
        T valor = inicio.valor;
        inicio = inicio.proximo;
        if (inicio == null) fim = null;
        tamanho--;
        return valor;
    }

    /** Read: olha o primeiro da fila sem tirar. */
    public T espiar() {
        if (estaVazia()) throw new NoSuchElementException("A fila está vazia");
        return inicio.valor;
    }

    /** Delete de um item qualquer (ex.: a confirmação foi cancelada). Devolve true se achou. */
    public boolean remover(Predicate<T> criterio) {
        No<T> anterior = null;
        for (No<T> atual = inicio; atual != null; anterior = atual, atual = atual.proximo) {
            if (criterio.test(atual.valor)) {
                if (anterior == null) inicio = atual.proximo;
                else anterior.proximo = atual.proximo;
                if (atual == fim) fim = anterior;
                tamanho--;
                return true;
            }
        }
        return false;
    }

    public boolean estaVazia() { return tamanho == 0; }

    public int tamanho() { return tamanho; }

    /** Itens na ordem da fila (do primeiro ao último). */
    public List<T> paraLista() {
        List<T> lista = new ArrayList<>(tamanho);
        for (No<T> atual = inicio; atual != null; atual = atual.proximo) lista.add(atual.valor);
        return lista;
    }
}
