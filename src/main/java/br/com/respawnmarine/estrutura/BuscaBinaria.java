package br.com.respawnmarine.estrutura;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * Busca binária (O(log n)). A lista PRECISA estar ordenada pela mesma chave e pelo mesmo
 * comparador usados na busca; senão o resultado não é confiável.
 */
public final class BuscaBinaria {

    private BuscaBinaria() {}

    /** Índice da PRIMEIRA ocorrência da chave, ou -1 se não existir. */
    public static <T, K> int primeiroIndice(List<T> ordenada, K chave, Function<T, K> chaveDe, Comparator<K> criterio) {
        int baixo = 0, alto = ordenada.size() - 1, achado = -1;
        while (baixo <= alto) {
            int meio = (baixo + alto) >>> 1;
            int r = criterio.compare(chaveDe.apply(ordenada.get(meio)), chave);
            if (r < 0) {
                baixo = meio + 1;
            } else {
                if (r == 0) achado = meio;   // guarda e continua à esquerda, atrás da primeira
                alto = meio - 1;
            }
        }
        return achado;
    }

    /** Todos os itens com a chave (como pode haver repetidos, anda para a frente a partir do primeiro). */
    public static <T, K> List<T> buscarTodos(List<T> ordenada, K chave, Function<T, K> chaveDe, Comparator<K> criterio) {
        List<T> encontrados = new ArrayList<>();
        int i = primeiroIndice(ordenada, chave, chaveDe, criterio);
        if (i < 0) return encontrados;
        while (i < ordenada.size() && criterio.compare(chaveDe.apply(ordenada.get(i)), chave) == 0) {
            encontrados.add(ordenada.get(i++));
        }
        return encontrados;
    }
}
