package Padaria.src;

public final class ValidadorEntrada {

    private static final String REGEX_TELEFONE = "^\\+2588\\d{8}$";
    private static final String REGEX_NOME = "^[\\p{L}\\p{M}\\s'.-]{2,80}$";
    private static final String REGEX_NUMERO_INTEIRO = "^\\d+$";
    private static final String REGEX_NUMERO_DECIMAL = "^\\d+(\\.\\d+)?$";

    private ValidadorEntrada() {}

    public static boolean telefoneValido(String telefone) {
        if (telefone == null) return false;
        return telefone.trim().matches(REGEX_TELEFONE);
    }

    public static String validarTelefone(String telefone) {
        if (telefone == null || telefone.trim().isEmpty()) {
            return "O contacto é obrigatório.";
        }
        String t = telefone.trim();
        if (!t.matches(REGEX_TELEFONE)) {
            return "Telefone inválido. Use o formato +2588XXXXXXXX (apenas números após +2588).";
        }
        return null;
    }

    public static String validarNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return "O nome é obrigatório.";
        }
        String n = nome.trim();
        if (!n.matches(REGEX_NOME)) {
            return "Nome inválido. Use apenas letras, espaços e hífen (mín. 2 caracteres).";
        }
        return null;
    }

    public static String validarTextoObrigatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            return campo + " é obrigatório.";
        }
        return null;
    }

    public static String validarInteiroPositivo(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            return campo + " é obrigatório.";
        }
        if (!valor.trim().matches(REGEX_NUMERO_INTEIRO)) {
            return campo + " deve ser um número inteiro positivo.";
        }
        try {
            int n = Integer.parseInt(valor.trim());
            if (n < 0) return campo + " não pode ser negativo.";
        } catch (NumberFormatException e) {
            return campo + " inválido.";
        }
        return null;
    }

    public static String validarDecimalPositivo(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            return campo + " é obrigatório.";
        }
        if (!valor.trim().matches(REGEX_NUMERO_DECIMAL)) {
            return campo + " deve ser um número válido (ex: 0.30).";
        }
        try {
            double n = Double.parseDouble(valor.trim());
            if (n <= 0) return campo + " deve ser maior que zero.";
        } catch (NumberFormatException e) {
            return campo + " inválido.";
        }
        return null;
    }

    public static String validarQuantidadeVenda(String valor) {
        String erro = validarInteiroPositivo(valor, "Quantidade");
        if (erro != null) return erro;
        int qtd = Integer.parseInt(valor.trim());
        if (qtd < 1) return "A quantidade mínima de venda é 1.";
        return null;
    }

    /** Permite apenas dígitos e o símbolo + no início (para campo de telefone em tempo real). */
    public static String filtrarEntradaTelefone(String texto) {
        if (texto == null || texto.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c == '+' && sb.length() == 0) {
                sb.append(c);
            } else if (Character.isDigit(c)) {
                sb.append(c);
            }
        }
        if (sb.length() > 13) {
            return sb.substring(0, 13);
        }
        return sb.toString();
    }
}
