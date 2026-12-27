package sgb.util;

/** Validações de CPF e ISBN (mesmas regras do front-end). */
public final class Documentos {

    private Documentos() {
    }

    public static String somenteDigitos(String texto) {
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }

    public static boolean cpfValido(String cpf) {
        String d = somenteDigitos(cpf);
        if (d.length() != 11 || d.matches("(\\d)\\1{10}")) {
            return false;
        }
        for (int tamanho = 9; tamanho <= 10; tamanho++) {
            int soma = 0;
            for (int i = 0; i < tamanho; i++) {
                soma += (d.charAt(i) - '0') * (tamanho + 1 - i);
            }
            int digito = (soma * 10) % 11;
            if (digito == 10) {
                digito = 0;
            }
            if (digito != d.charAt(tamanho) - '0') {
                return false;
            }
        }
        return true;
    }

    /** ISBN com 10 ou 13 dígitos (hífens e espaços são ignorados). */
    public static boolean isbnValido(String isbn) {
        int tamanho = somenteDigitos(isbn).length();
        return tamanho == 10 || tamanho == 13;
    }
}
