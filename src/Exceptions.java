public class Exceptions extends RuntimeException {
    // me falaram que era bom colocar isso pra pelo menos ter um parametro do que ta acontecendo,
    // ai eu fui la e tlg ne
    // "reinterpretei" kk
    public Exceptions (String message) {
        super(message);
    }
    public static Exceptions invalidToken(String token, int line) {
        return new Exceptions("Token invalido na linha " + line + ": " + token);
    }
    public static Exceptions invalidCharacter(char c, int line) {
        return new Exceptions("Caractere invalido na linha " + line + ": " + c);
    }
    public static Exceptions unknownToken(String token, int line) {
        return new Exceptions("Token desconhecido na linha " + line + ": " + token);
    }
    public static Exceptions invalidKeyword(String token,int line) {
        return new Exceptions("Palavra chave invalida na linha " + line + ": " + token);

    }
}