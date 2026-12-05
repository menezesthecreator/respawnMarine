package br.com.respawnmarine;

import br.com.respawnmarine.estrutura.BuscaBinaria;
import br.com.respawnmarine.estrutura.FilaEncadeada;
import br.com.respawnmarine.estrutura.Ordenacao;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class EstruturaDadosTest {

    @Test
    void filaSaiNaOrdemDeChegada() {
        FilaEncadeada<String> fila = new FilaEncadeada<>();
        fila.enfileirar("A");
        fila.enfileirar("B");
        fila.enfileirar("C");
        assertEquals("A", fila.espiar());
        assertEquals("A", fila.desenfileirar());
        assertEquals("B", fila.desenfileirar());
        assertEquals(1, fila.tamanho());
        assertEquals(List.of("C"), fila.paraLista());
    }

    @Test
    void filaVaziaLancaErro() {
        FilaEncadeada<String> fila = new FilaEncadeada<>();
        assertTrue(fila.estaVazia());
        assertThrows(NoSuchElementException.class, fila::desenfileirar);
    }

    @Test
    void removeDoMeioEDoFimMantendoAFilaConsistente() {
        FilaEncadeada<Integer> fila = new FilaEncadeada<>();
        for (int i = 1; i <= 4; i++) fila.enfileirar(i);
        assertTrue(fila.remover(x -> x == 2));
        assertTrue(fila.remover(x -> x == 4));
        assertFalse(fila.remover(x -> x == 99));
        fila.enfileirar(5);   // o fim precisa ter sido atualizado ao remover o 4
        assertEquals(List.of(1, 3, 5), fila.paraLista());
    }

    @Test
    void mergeSortOrdenaEMantemOriginalIntacto() {
        List<Integer> original = List.of(5, 3, 9, 1, 3, 7);
        assertEquals(List.of(1, 3, 3, 5, 7, 9), Ordenacao.mergeSort(original, Comparator.naturalOrder()));
        assertEquals(List.of(5, 3, 9, 1, 3, 7), original);
    }

    @Test
    void buscaBinariaAchaPrimeiroERepetidos() {
        List<String> locais = Ordenacao.mergeSort(
                List.of("Boa Viagem", "Piedade", "Candeias", "piedade", "Porto de Galinhas"),
                String.CASE_INSENSITIVE_ORDER);
        assertEquals(2, BuscaBinaria.buscarTodos(locais, "PIEDADE", s -> s, String.CASE_INSENSITIVE_ORDER).size());
        assertEquals(0, BuscaBinaria.primeiroIndice(locais, "boa viagem", s -> s, String.CASE_INSENSITIVE_ORDER));
        assertEquals(-1, BuscaBinaria.primeiroIndice(locais, "Itamaracá", s -> s, String.CASE_INSENSITIVE_ORDER));
    }
}
