import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner oScanner = new Scanner(System.in);

        System.out.println("=================================");
        System.out.println(" ANALISADOR LÉXICO - PORTULANG");
        System.out.println("=================================");
        System.out.println();
        System.out.println("Digite seu código.");
        System.out.println("Para finalizar a digitação, escreva FIM-ENTRADA.");
        System.out.println("O código da linguagem deve terminar com a palavra reservada 'fim'.");
        System.out.println();

        StringBuilder oCodigo = new StringBuilder();

        while (true) {

            String sLinha = oScanner.nextLine();

            if (sLinha.equalsIgnoreCase("FIM-ENTRADA")) {
                break;
            }

            oCodigo.append(sLinha).append("\n");
        }

        Lexer oLexer = new Lexer();
        List<Token> oTokens = oLexer.analisar(oCodigo.toString());

        System.out.println();
        System.out.println("===== TOKENS RECONHECIDOS =====");
        System.out.println();

        boolean bErroLexico = false;

        for (Token oToken : oTokens) {
            System.out.println(oToken);

            if (oToken.getTipo() == TipoToken.ERRO) {
                bErroLexico = true;
            }
        }

        if (bErroLexico) {
            System.out.println();
            System.out.println("ANÁLISE FINALIZADA COM ERROS LÉXICOS.");
            oScanner.close();
            return;
        }

        System.out.println();
        System.out.println("===== ANÁLISE SINTÁTICA =====");
        System.out.println();

        Parser oParser = new Parser();
        boolean bErroSintatico = oParser.validar(oTokens);

        System.out.println();

        if (bErroSintatico) {
            System.out.println("ANÁLISE FINALIZADA COM ERROS.");
        } else {
            System.out.println("ANÁLISE FINALIZADA SEM ERROS.");
        }

        oScanner.close();
    }
}