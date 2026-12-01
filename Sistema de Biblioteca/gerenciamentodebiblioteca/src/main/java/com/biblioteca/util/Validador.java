package com.biblioteca.util;

/** Validações e normalizações de dados de entrada. */
public final class Validador {
    private Validador() {}

    public static String somenteDigitos(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    /** Valida CPF (11 dígitos + dígitos verificadores). */
    public static boolean cpfValido(String cpf) {
        String d = somenteDigitos(cpf);
        if (d.length() != 11 || d.chars().distinct().count() == 1) return false;
        for (int n = 9; n <= 10; n++) {
            int soma = 0;
            for (int i = 0; i < n; i++) soma += (d.charAt(i) - '0') * (n + 1 - i);
            int dv = (soma * 10 % 11) % 10;
            if (dv != d.charAt(n) - '0') return false;
        }
        return true;
    }

    public static boolean emailValido(String email) {
        return email != null && email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    }

    /** Remove hífens/espaços do ISBN e deixa em maiúsculas. */
    public static String normalizarIsbn(String isbn) {
        return isbn == null ? "" : isbn.replaceAll("[\\s-]", "").toUpperCase();
    }

    /** ISBN-13 (13 dígitos) ou ISBN-10 (9 dígitos + dígito ou X). */
    public static boolean isbnValido(String isbnNormalizado) {
        return isbnNormalizado.matches("\\d{13}|\\d{9}[\\dX]");
    }
}
