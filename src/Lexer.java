import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Lexer {

    private final Set<String> palavrasReservadas = Set.of(
            "programa",
            "inicio",
            "fim",
            "inteiro",
            "real",
            "texto",
            "logico",
            "se",
            "senao",
            "enquanto",
            "para",
            "funcao",
            "procedimento",
            "retorne",
            "verdadeiro",
            "falso",
            "escreva",
            "leia"
    );

    public List<Token> analisar(String sCodigo) {

        List<Token> tokens = new ArrayList<>();

        int linha = 1;
        int coluna = 1;
        int i = 0;

        while (i < sCodigo.length()) {

            char c = sCodigo.charAt(i);

            if (c == '\n') {
                linha++;
                coluna = 1;
                i++;
                continue;
            }

            if (Character.isWhitespace(c)) {
                coluna++;
                i++;
                continue;
            }

            int colunaInicial = coluna;

            if (c == '"' || c == '\'') {

                char aspas = c;
                StringBuilder texto = new StringBuilder();
                texto.append(c);

                i++;
                coluna++;

                boolean fechou = false;

                while (i < sCodigo.length()) {

                    char atual = sCodigo.charAt(i);

                    if (atual == '\n') {
                        tokens.add(new Token(
                                TipoToken.ERRO,
                                "String não finalizada",
                                linha,
                                colunaInicial
                        ));
                        return tokens;
                    }

                    texto.append(atual);

                    if (atual == aspas) {
                        fechou = true;
                        i++;
                        coluna++;
                        break;
                    }

                    i++;
                    coluna++;
                }

                if (!fechou) {
                    tokens.add(new Token(
                            TipoToken.ERRO,
                            "String não finalizada",
                            linha,
                            colunaInicial
                    ));
                    return tokens;
                }

                tokens.add(new Token(
                        TipoToken.STRING,
                        texto.toString(),
                        linha,
                        colunaInicial
                ));

                continue;
            }

            if (Character.isLetter(c) || c == '_') {

                StringBuilder palavra = new StringBuilder();

                while (i < sCodigo.length()) {

                    char atual = sCodigo.charAt(i);

                    if (Character.isLetterOrDigit(atual) || atual == '_') {
                        palavra.append(atual);
                        i++;
                        coluna++;
                    } else {
                        break;
                    }
                }

                String lexema = palavra.toString();

                if (palavrasReservadas.contains(lexema.toLowerCase())) {
                    tokens.add(new Token(
                            TipoToken.PALAVRA_RESERVADA,
                            lexema,
                            linha,
                            colunaInicial
                    ));
                } else {
                    tokens.add(new Token(
                            TipoToken.IDENTIFICADOR,
                            lexema,
                            linha,
                            colunaInicial
                    ));
                }

                continue;
            }

            if (Character.isDigit(c)) {

                StringBuilder numero = new StringBuilder();
                boolean temPonto = false;

                while (i < sCodigo.length()) {

                    char atual = sCodigo.charAt(i);

                    if (Character.isDigit(atual)) {
                        numero.append(atual);
                        i++;
                        coluna++;
                    } else if (atual == '.') {

                        if (temPonto) {
                            tokens.add(new Token(
                                    TipoToken.ERRO,
                                    "Número real inválido: " + numero + ".",
                                    linha,
                                    coluna
                            ));
                            return tokens;
                        }

                        temPonto = true;
                        numero.append(atual);
                        i++;
                        coluna++;

                    } else {
                        break;
                    }
                }

                if (numero.toString().endsWith(".")) {
                    tokens.add(new Token(
                            TipoToken.ERRO,
                            "Número real inválido: " + numero,
                            linha,
                            colunaInicial
                    ));
                    return tokens;
                }

                if (temPonto) {
                    tokens.add(new Token(
                            TipoToken.REAL,
                            numero.toString(),
                            linha,
                            colunaInicial
                    ));
                } else {
                    tokens.add(new Token(
                            TipoToken.INTEIRO,
                            numero.toString(),
                            linha,
                            colunaInicial
                    ));
                }

                continue;
            }

            if (c == '%' && i + 1 < sCodigo.length() && sCodigo.charAt(i + 1) == '%') {
                tokens.add(new Token(
                        TipoToken.OPERADOR,
                        "%%",
                        linha,
                        colunaInicial
                ));

                i += 2;
                coluna += 2;
                continue;
            }

            if (i + 1 < sCodigo.length()) {

                String operadorDuplo = "" + c + sCodigo.charAt(i + 1);

                if (
                        operadorDuplo.equals("<=") ||
                                operadorDuplo.equals(">=") ||
                                operadorDuplo.equals("==") ||
                                operadorDuplo.equals("!=")
                ) {
                    tokens.add(new Token(
                            TipoToken.OPERADOR,
                            operadorDuplo,
                            linha,
                            colunaInicial
                    ));

                    i += 2;
                    coluna += 2;
                    continue;
                }
            }

            if ("+-*/^<>=!&|".indexOf(c) >= 0) {
                tokens.add(new Token(
                        TipoToken.OPERADOR,
                        String.valueOf(c),
                        linha,
                        colunaInicial
                ));

                i++;
                coluna++;
                continue;
            }

            if ("(){}[];,".indexOf(c) >= 0) {
                tokens.add(new Token(
                        TipoToken.DELIMITADOR,
                        String.valueOf(c),
                        linha,
                        colunaInicial
                ));

                i++;
                coluna++;
                continue;
            }

            tokens.add(new Token(
                    TipoToken.ERRO,
                    "Símbolo inválido: " + c,
                    linha,
                    colunaInicial
            ));

            return tokens;
        }

        return tokens;
    }
}