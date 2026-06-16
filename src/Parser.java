import java.util.List;
import java.util.Stack;

public class Parser {

    public boolean validar(List<Token> tokens) {

        boolean erro = false;

        Stack<Token> pilhaParenteses = new Stack<>();
        Stack<Token> pilhaChaves = new Stack<>();
        Stack<Token> pilhaColchetes = new Stack<>();

        for (int i = 0; i < tokens.size(); i++) {

            Token atual = tokens.get(i);
            String lexema = atual.getLexema();

            if (lexema.equals("(")) {
                pilhaParenteses.push(atual);
            }

            else if (lexema.equals(")")) {
                if (pilhaParenteses.isEmpty()) {
                    mostrarErro(atual, "Parêntese ')' fechado sem abertura.");
                    erro = true;
                } else {
                    pilhaParenteses.pop();
                }
            }

            else if (lexema.equals("{")) {
                pilhaChaves.push(atual);
            }

            else if (lexema.equals("}")) {
                if (pilhaChaves.isEmpty()) {
                    mostrarErro(atual, "Chave '}' fechada sem abertura.");
                    erro = true;
                } else {
                    pilhaChaves.pop();
                }
            }

            else if (lexema.equals("[")) {
                pilhaColchetes.push(atual);
            }

            else if (lexema.equals("]")) {
                if (pilhaColchetes.isEmpty()) {
                    mostrarErro(atual, "Colchete ']' fechado sem abertura.");
                    erro = true;
                } else {
                    pilhaColchetes.pop();
                }
            }

            if (ehTipoVariavel(lexema)) {

                if (i + 1 >= tokens.size()) {
                    mostrarErro(atual, "Esperado identificador após '" + lexema + "'.");
                    erro = true;
                }

                else if (tokens.get(i + 1).getTipo() != TipoToken.IDENTIFICADOR) {
                    mostrarErro(tokens.get(i + 1), "Esperado identificador após '" + lexema + "'.");
                    erro = true;
                }
            }

            if (lexema.equals("=")) {

                if (i + 1 >= tokens.size()) {
                    mostrarErro(atual, "Esperado valor após '='.");
                    erro = true;
                }

                else if (!ehValorValido(tokens.get(i + 1))) {
                    mostrarErro(tokens.get(i + 1), "Valor inválido após '='.");
                    erro = true;
                }
            }

            if (lexema.equalsIgnoreCase("se") || lexema.equalsIgnoreCase("enquanto")) {

                if (i + 1 >= tokens.size()) {
                    mostrarErro(atual, "Esperada condição após '" + lexema + "'.");
                    erro = true;
                }

                else if (
                        tokens.get(i + 1).getTipo() == TipoToken.OPERADOR ||
                                tokens.get(i + 1).getLexema().equals("{")
                ) {
                    mostrarErro(tokens.get(i + 1), "Condição inválida após '" + lexema + "'.");
                    erro = true;
                }
            }

            if (isOperadorBinario(lexema)) {

                if (i == 0 || i + 1 >= tokens.size()) {
                    mostrarErro(atual, "Operador '" + lexema + "' incompleto.");
                    erro = true;
                }

                else {
                    Token anterior = tokens.get(i - 1);
                    Token proximo = tokens.get(i + 1);

                    if (!ehValorValido(anterior) && !anterior.getLexema().equals(")")) {
                        mostrarErro(atual, "Falta valor antes do operador '" + lexema + "'.");
                        erro = true;
                    }

                    if (!ehValorValido(proximo) && !proximo.getLexema().equals("(")) {
                        mostrarErro(atual, "Falta valor depois do operador '" + lexema + "'.");
                        erro = true;
                    }
                }
            }
        }

        while (!pilhaParenteses.isEmpty()) {
            Token abertura = pilhaParenteses.pop();
            mostrarErro(abertura, "Parêntese '(' aberto e não fechado.");
            erro = true;
        }

        while (!pilhaChaves.isEmpty()) {
            Token abertura = pilhaChaves.pop();
            mostrarErro(abertura, "Chave '{' aberta e não fechada.");
            erro = true;
        }

        while (!pilhaColchetes.isEmpty()) {
            Token abertura = pilhaColchetes.pop();
            mostrarErro(abertura, "Colchete '[' aberto e não fechado.");
            erro = true;
        }

        if (!tokens.isEmpty()) {
            Token ultimo = tokens.get(tokens.size() - 1);

            if (!ultimo.getLexema().equalsIgnoreCase("fim")) {
                mostrarErro(ultimo, "O programa deve terminar com a palavra reservada 'fim'.");
                erro = true;
            }
        }

        return erro;
    }

    private boolean ehTipoVariavel(String lexema) {
        return lexema.equalsIgnoreCase("inteiro") ||
                lexema.equalsIgnoreCase("real") ||
                lexema.equalsIgnoreCase("texto") ||
                lexema.equalsIgnoreCase("logico");
    }

    private boolean ehValorValido(Token token) {
        return token.getTipo() == TipoToken.IDENTIFICADOR ||
                token.getTipo() == TipoToken.INTEIRO ||
                token.getTipo() == TipoToken.REAL ||
                token.getTipo() == TipoToken.STRING ||
                token.getLexema().equalsIgnoreCase("verdadeiro") ||
                token.getLexema().equalsIgnoreCase("falso");
    }

    private boolean isOperadorBinario(String lexema) {
        return lexema.equals("+") ||
                lexema.equals("-") ||
                lexema.equals("*") ||
                lexema.equals("/") ||
                lexema.equals("^") ||
                lexema.equals("<") ||
                lexema.equals(">") ||
                lexema.equals("<=") ||
                lexema.equals(">=") ||
                lexema.equals("==") ||
                lexema.equals("!=") ||
                lexema.equals("%%") ||
                lexema.equals("&") ||
                lexema.equals("|");
    }

    private void mostrarErro(Token token, String mensagem) {
        System.out.println(
                "ERRO SINTÁTICO -> " +
                        mensagem +
                        " Linha: " +
                        token.getLinha() +
                        ", Coluna: " +
                        token.getColuna()
        );
    }
}