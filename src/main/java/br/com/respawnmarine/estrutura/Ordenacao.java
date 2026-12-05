package br.com.respawnmarine.estrutura;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Ordenação por Merge Sort (divide e conquista, O(n log n), estável). Devolve uma lista nova. */
public final class Ordenacao {

    private Ordenacao() {}

    public static <T> List<T> mergeSort(List<T> lista, Comparator<? super T> criterio) {
        if (lista.size() <= 1) return new ArrayList<>(lista);
        int meio = lista.size() / 2;
        List<T> esquerda = mergeSort(lista.subList(0, meio), criterio);
        List<T> direita = mergeSort(lista.subList(meio, lista.size()), criterio);
        return intercalar(esquerda, direita, criterio);
    }

    private static <T> List<T> intercalar(List<T> esq, List<T> dir, Comparator<? super T> criterio) {
        List<T> resultado = new ArrayList<>(esq.size() + dir.size());
        int i = 0, j = 0;
        while (i < esq.size() && j < dir.size()) {
            // <= 0 mantém a ordem original entre empatados (estável)
            if (criterio.compare(esq.get(i), dir.get(j)) <= 0) resultado.add(esq.get(i++));
            else resultado.add(dir.get(j++));
        }
        while (i < esq.size()) resultado.add(esq.get(i++));
        while (j < dir.size()) resultado.add(dir.get(j++));
        return resultado;
    }
}
