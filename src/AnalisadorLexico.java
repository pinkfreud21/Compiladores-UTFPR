import java.util.HashMap;
/*
 * Aqui tem muita coisa acontecendo mas assim em resumo:
 * le o arquivo na main e no filescan la
 * joga pra ca, e faz todas as verificacoes em if e elses pq ne
 * muriel adora um if e else
 * aqui tambem tem a tabela de simbolos, que basicamente armazena as variaveis que ja foram declaradas
 * e tambem as palavras chave, que sao reconhecidas aqui
 * e retorna o token pra main
 *
 *
 * TUdo que eu nao aprendi em POO eu usei aqui,
 * e tudo que o muriel mais odeia tambem ta ai kkk
 * Salve Lucio e Mureil
 */
public class AnalisadorLexico {
    private FileScan breader;
    private String currentLine;
    private int currentPos;
    private int lineNumber;
    private HashMap<String, Token> symbolTable;

    public AnalisadorLexico(String filename) {
        this.breader = new FileScan(filename);
        this.currentLine = breader.nextLine();
        this.currentPos = 0;
        this.lineNumber = 1;
        this.symbolTable = new HashMap<>(); // essa porra aqui funciona kkkkkkkkkkkkkkkkkkkkk
    }

    public Token nextToken() {;
        while (this.currentLine != null) {
            while (this.currentPos < this.currentLine.length()) {
                char actualChar = this.currentLine.charAt(this.currentPos);

                // Ignorar espacos, tabs e retorno de carro
                if (actualChar == ' ' || actualChar == '\t' || actualChar == '\r') {
                    this.currentPos++;
                    continue;
                }

                // Lidar com comentarios de linha
                if (actualChar == '#') {
                    this.currentPos = this.currentLine.length(); // Pula o resto da linha
                    continue;
                }

                // Lidar com operadores e delimitadores de um caractere
                switch (actualChar) {
                    case '+':
                        this.currentPos++;
                        return new Token(TokenType.OpAritSoma, "+", this.lineNumber);
                    case '-':
                        this.currentPos++;
                        return new Token(TokenType.OpAritSub, "-", this.lineNumber);
                    case '*':
                        this.currentPos++;
                        return new Token(TokenType.OpAritMult, "*", this.lineNumber);
                    case '/':
                        this.currentPos++;
                        return new Token(TokenType.OpAritDiv, "/", this.lineNumber);
                    case '(':
                        this.currentPos++;
                        return new Token(TokenType.AbrePar, "(", this.lineNumber);
                    case ')':
                        this.currentPos++;
                        return new Token(TokenType.FechaPar, ")", this.lineNumber);
                    case '{':
                        this.currentPos++;
                        return new Token(TokenType.DelimAbre, "{", this.lineNumber);
                    case '}':
                        this.currentPos++;
                        return new Token(TokenType.DelimFecha, "}", this.lineNumber);
                    case '=':
                        if (this.currentPos + 1 < this.currentLine.length() && this.currentLine.charAt(this.currentPos + 1) == '=') {
                            this.currentPos += 2;
                            return new Token(TokenType.OpRelIgual, "==", this.lineNumber);
                        } else {
                            this.currentPos++;
                            return new Token(TokenType.Atrib, "=", this.lineNumber);
                        }
                    case '<':
                        if (this.currentPos + 1 < this.currentLine.length() && this.currentLine.charAt(this.currentPos + 1) == '=') {
                            this.currentPos += 2;
                            return new Token(TokenType.OpRelMenorIgual, "<=", this.lineNumber);
                        } else {
                            this.currentPos++;
                            return new Token(TokenType.OpRelMenor, "<", this.lineNumber);
                        }
                    case '>':
                        if (this.currentPos + 1 < this.currentLine.length() && this.currentLine.charAt(this.currentPos + 1) == '=') {
                            this.currentPos += 2;
                            return new Token(TokenType.OpRelMaiorIgual, ">=", this.lineNumber);
                        } else {
                            this.currentPos++;
                            return new Token(TokenType.OpRelMaior, ">", this.lineNumber);
                        }
                    case '!':
                        if (this.currentPos + 1 < this.currentLine.length() && this.currentLine.charAt(this.currentPos + 1) == '=') {
                            this.currentPos += 2;
                            return new Token(TokenType.OpRelDif, "!=", this.lineNumber);
                        } else {
                            System.err.println("Erro lexico na linha " + this.lineNumber + ": caractere '!' isolado.");
                            this.currentPos++;
                        }
                        break;
                    case '&':
                        if (this.currentPos + 1 < this.currentLine.length() && this.currentLine.charAt(this.currentPos + 1) == '&') {
                            this.currentPos += 2;
                            return new Token(TokenType.OpBoolE, "&&", this.lineNumber);
                        } else {
                            System.err.println("Erro lexico na linha " + this.lineNumber + ": caractere '&' isolado.");
                            this.currentPos++;
                        }
                        break;
                    case '|':
                        if (this.currentPos + 1 < this.currentLine.length() && this.currentLine.charAt(this.currentPos + 1) == '|') {
                            this.currentPos += 2;
                            return new Token(TokenType.OpBoolOu, "||", this.lineNumber);
                        } else {
                            System.err.println("Erro lexico na linha " + this.lineNumber + ": caractere '|' isolado.");
                            this.currentPos++;
                        }
                        break;

                    case ':':
                        // se for ":" atribui como Delim, se for ":=" atribui como Atrib
                        if (this.currentPos + 1 < this.currentLine.length() && this.currentLine.charAt(this.currentPos + 1) == '=') {
                            this.currentPos += 2;
                            return new Token(TokenType.Atrib, ":=", this.lineNumber);
                        } else {
                            this.currentPos++;
                            return new Token(TokenType.Delim, ":", this.lineNumber);
                        }
                        // se loco, aqui eu cozinhei legla
                    case '[':
                        this.currentPos++;
                        return new Token(TokenType.DelimAbre, "[", this.lineNumber);
                    case ']':
                        this.currentPos++;
                        return new Token(TokenType.DelimFecha, "]", this.lineNumber);
                    case '"':
                        int begin = this.currentPos;
                        this.currentPos++;
                        while (this.currentPos < this.currentLine.length() && this.currentLine.charAt(this.currentPos) != '"') {
                            this.currentPos++;
                        }
                        if (this.currentPos < this.currentLine.length()) {
                            String str = this.currentLine.substring(begin + 1, this.currentPos);
                            this.currentPos++;
                            return new Token(TokenType.Cadeia, str, this.lineNumber);
                        } else {
                            System.err.println("Erro lexico na linha " + this.lineNumber + ": cadeia nao fechada.");
                            return null;
                        }
                    default:
                        if (Character.isDigit(actualChar)) {
                            int beginNum = this.currentPos;
                            boolean isReal = false;
                            while (this.currentPos < this.currentLine.length() && (Character.isDigit(this.currentLine.charAt(this.currentPos)) || this.currentLine.charAt(this.currentPos) == '.')) {
                                if (this.currentLine.charAt(this.currentPos) == '.') {
                                    if (isReal) {
                                        System.err.println("Erro lexico na linha " + this.lineNumber + ": numero real com mais de um ponto.");
                                        this.currentPos++;
                                        return null;
                                    }
                                    isReal = true;
                                }
                                this.currentPos++;
                            }
                            String numStr = this.currentLine.substring(beginNum, this.currentPos);
                            if (isReal) {
                                return new Token(TokenType.NumReal, numStr, this.lineNumber);
                            } else {
                                return new Token(TokenType.NumInt, numStr, this.lineNumber);
                            }
                        } else if (Character.isLetter(actualChar) || actualChar == '_') {
                            int beginVar = this.currentPos;
                            while (this.currentPos < this.currentLine.length() && (Character.isLetterOrDigit(this.currentLine.charAt(this.currentPos)) || this.currentLine.charAt(this.currentPos) == '_')) {
                                this.currentPos++;
                            }
                            String varStr = this.currentLine.substring(beginVar, this.currentPos);

                            // Verificar keywords
                            switch (varStr.toUpperCase()) {
                                case "DECLARAR":
                                    return new Token(TokenType.PCDec, varStr, this.lineNumber);
                                case "PROGRAMA":
                                    return new Token(TokenType.PCProg, varStr, this.lineNumber);
                                case "INTEGER":
                                    return new Token(TokenType.PCInt, varStr, this.lineNumber);
                                case "REAL":
                                    return new Token(TokenType.PCReal, varStr, this.lineNumber);
                                case "LER":
                                    return new Token(TokenType.PCLer, varStr, this.lineNumber);
                                case "IMPRIMIR":
                                    return new Token(TokenType.PCImprimir, varStr, this.lineNumber);
                                case "SE":
                                    return new Token(TokenType.PCSe, varStr, this.lineNumber);
                                case "ENTAO":
                                    return new Token(TokenType.PCEntao, varStr, this.lineNumber);
                                case "SENAO":
                                    return new Token(TokenType.PCSenao, varStr, this.lineNumber);
                                case "ENQTO":
                                    return new Token(TokenType.PCEnqto, varStr, this.lineNumber);
                                case "INICIO":
                                    return new Token(TokenType.PCIni, varStr, this.lineNumber);
                                case "FINAL":
                                    return new Token(TokenType.PCFim, varStr, this.lineNumber);
                                default:
                                    // Se nao for palavra-chave, eh uma variavel
                                    // Adiciona a tabela de simbolos se ainda nao existir
                                    if (!symbolTable.containsKey(varStr)) {
                                        symbolTable.put(varStr, new Token(TokenType.Var, varStr, this.lineNumber));
                                    }
                                    return new Token(TokenType.Var, varStr, this.lineNumber);
                            }

                        } else {
                            System.err.println("Erro lexico na linha " + this.lineNumber + ": caractere invalido '" + actualChar + "'.");
                            this.currentPos++;
                        }
                        break;
                }
            }
            this.currentLine = breader.nextLine();
            this.currentPos = 0;
            if (this.currentLine != null) {
                this.lineNumber++;
            }
        }
        return new Token(TokenType.EoF, "End of file", this.lineNumber);
    }
}