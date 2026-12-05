package br.com.respawnmarine.model.enums;

/** Níveis de gamificação. Valores iniciais de exemplo: ajuste os critérios com o professor/cliente. */
public enum Nivel {
    INICIANTE("Iniciante", 0),
    VOLUNTARIO("Voluntário", 5),
    GUARDIAO_DA_PRAIA("Guardião da Praia", 25),
    PROTETOR_DO_MAR("Protetor do Mar", 75),
    LENDA_DO_OCEANO("Lenda do Oceano", 150);

    private final String rotulo;
    private final int estrelasMinimas;

    Nivel(String rotulo, int estrelasMinimas) {
        this.rotulo = rotulo;
        this.estrelasMinimas = estrelasMinimas;
    }

    public String getRotulo() { return rotulo; }
    public int getEstrelasMinimas() { return estrelasMinimas; }

    public static Nivel paraEstrelas(long estrelas) {
        Nivel atual = INICIANTE;
        for (Nivel n : values()) {
            if (estrelas >= n.estrelasMinimas) atual = n;
        }
        return atual;
    }
}
