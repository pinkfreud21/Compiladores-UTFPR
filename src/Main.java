import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Stack;
import java.util.ArrayList;
import java.util.List;
public class Main {
    public static void main(String[] args) {
    /*
    * se nao funcionar o problema ta no teu pc (linux bomba),
    * no meu ta funcionando :D
     */
        String filename = "programa1.gyh";
        AnalisadorLexico seila = new AnalisadorLexico(filename);
        List<Token> tokens = new ArrayList<>();
        Token token;
        do {
            token = seila.nextToken();
            if (token != null) {
                System.out.println(token.toString());
            }
        } while (token != null && token.toString().contains("EoF") == false);
        // bom, essa porra ta funcionando, gloria pra crl    <- Isso no foi no analisador Lexico kkk
        // Agora chegou o monstro do Sintatioc

        System.out.println("Analise Sintatica");
        try {
            VerificadorSintatico sintatico = new VerificadorSintatico(tokens);
            sintatico.iniciarAnalise();

        } catch (SintException e) {
            System.err.println(e.getMessage());
        } catch (Exception e) {
            System.err.println(e.getMessage());
            e.printStackTrace();
        }
        System.out.println("--> Se chegou aqui passou <--");
    }


}
