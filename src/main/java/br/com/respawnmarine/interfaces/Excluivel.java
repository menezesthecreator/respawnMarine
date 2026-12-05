package br.com.respawnmarine.interfaces;

import br.com.respawnmarine.model.Usuario;

/** Contrato de quem pode ser excluído e por quem; cada classe define a sua própria regra. */
public interface Excluivel {
    boolean podeSerExcluidoPor(Usuario usuario);
}
