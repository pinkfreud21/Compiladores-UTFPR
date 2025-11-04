// classe Token
// serve para representar um token que vai ser retornado depois que le um arquivo de testes
public class Token {
    private TokenType type; // tipo do token, baseado no datasheet da tabaldo
    private String lexemes; // lexema do token, basicamente e o que o tken representa
    private int line; // a linha ne, tlg


    public Token(TokenType type, String lexemes, int line) {
        this.type = type;
        this.lexemes = lexemes;
        this.line = line;
    }
    @Override
    public String toString() {
        return "<" + type + ", " + lexemes + ", " + line + ">";
    }

    public TokenType getType() {
        return type;
    }

    public String getLexemes() {
        return lexemes;
    }

    public int getLine() {
        return line;
    }
}
