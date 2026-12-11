package Padaria.src;

public enum TipoFarinha {
    BRANCA("Branca"),
    CASTANHA("Castanha");

    private final String descricao;
    TipoFarinha(String descricao) { this.descricao = descricao; }
    public String getDescricao() { return descricao; }

    @Override
    public String toString() { return descricao; }
}
