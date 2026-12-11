package Padaria.src;

public enum Apresentacao {
    NORMAL("Normal"),
    DE_FORMA("De Forma");

    private final String descricao;
    Apresentacao(String descricao) { this.descricao = descricao; }
    public String getDescricao() { return descricao; }

    @Override
    public String toString() { return descricao; }
}
