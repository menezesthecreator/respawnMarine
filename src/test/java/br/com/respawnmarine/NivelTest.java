package br.com.respawnmarine;

import br.com.respawnmarine.model.enums.Nivel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NivelTest {
    @Test
    void calculaNivelPelasEstrelas() {
        assertEquals(Nivel.INICIANTE, Nivel.paraEstrelas(0));
        assertEquals(Nivel.VOLUNTARIO, Nivel.paraEstrelas(5));
        assertEquals(Nivel.VOLUNTARIO, Nivel.paraEstrelas(24));
        assertEquals(Nivel.GUARDIAO_DA_PRAIA, Nivel.paraEstrelas(25));
        assertEquals(Nivel.LENDA_DO_OCEANO, Nivel.paraEstrelas(1000));
    }
}
