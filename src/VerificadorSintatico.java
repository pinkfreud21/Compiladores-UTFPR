import java.util.List;

/**
 * Esta classe realiza a análise sintática do código-fonte.
 * Sinceramento eu fiquei mais perdido do qualquer coisa nesse coddigo
 * Pq eu esqueci de comentar igual eu fi zno lexico.
 * Mas eu deixei as regras que eu tava seguindo no cabecalho de cada funcao
 * "Ah, mas ainda esta dificil de entender." -> eu sei, e sinceramente nao e problema meu tmj.
 */
public class VerificadorSintatico {

    private List<Token> sequenciaDeTokens;
    private int ponteiro;

    public VerificadorSintatico(List<Token> listaDeTokens) {
        this.sequenciaDeTokens = listaDeTokens;
        this.ponteiro = 0;
    }

    // faz funcionar
    public void iniciarAnalise() {
        analisarPrograma();
    }

    // Vverifica o token quie esta vindio, e se for o que estiver sendo espero, passa para o proximo e consome o token
    private void consumirToken(TokenType tipoEsperado) {
        if (ponteiro < sequenciaDeTokens.size() && sequenciaDeTokens.get(ponteiro).getType() == tipoEsperado) {
            ponteiro++;
        } else if (ponteiro >= sequenciaDeTokens.size()) {
            throw SintException.endOfFileExpected(tipoEsperado);
        } else {
            throw SintException.expectedToken(tipoEsperado, sequenciaDeTokens.get(ponteiro));
        }
    }

    // Retorna o tipo do token atual sem consumir
    private TokenType tokenAtual() {
        if (ponteiro >= sequenciaDeTokens.size()) {
            return TokenType.EoF; // Retorna fim de arquivo se a lista acabou
        }
        return sequenciaDeTokens.get(ponteiro).getType();
    }

    // Regra: Programa -> 'PROGRAMA' BlocoDeclaracoes 'INICIO' BlocoComandos 'FINAL'
    public void analisarPrograma() {
        consumirToken(TokenType.PCProg);
        analisarBlocoDeclaracoes();
        consumirToken(TokenType.PCIni);
        analisarBlocoComandos();
        consumirToken(TokenType.PCFim);
    }

    // Regra: BlocoDeclaracoes -> DeclaracaoUnica BlocoDeclaracoes | ε
    public void analisarBlocoDeclaracoes() {
        while (tokenAtual() == TokenType.Var) {
            analisarDeclaracaoUnica();
        }
    }

    // Regra: DeclaracaoUnica -> VARIAVEL ':' TipoVariavel
    public void analisarDeclaracaoUnica() {
        consumirToken(TokenType.Var);
        consumirToken(TokenType.Delim);
        analisarTipoVariavel();
    }

    // Regra: TipoVariavel -> 'INTEGER' | 'REAL'
    public void analisarTipoVariavel() {
        if (tokenAtual() == TokenType.PCInt) {
            consumirToken(TokenType.PCInt);
        } else if (tokenAtual() == TokenType.PCReal) {
            consumirToken(TokenType.PCReal);
        } else {
            throw SintException.unexpectedToken(sequenciaDeTokens.get(ponteiro));
        }
    }

    // Regra: ExpressaoAritmetica -> Termo ContinuacaoExpressao
    public void analisarExpressaoAritmetica() {
        analisarTermo();
        analisarContinuacaoExpressao();
    }

    // Regra: ContinuacaoExpressao -> '+' Termo ContinuacaoExpressao | '-' Termo ContinuacaoExpressao | ε
    public void analisarContinuacaoExpressao() {
        if (tokenAtual() == TokenType.OpAritSoma) {
            consumirToken(TokenType.OpAritSoma);
            analisarTermo();
            analisarContinuacaoExpressao();
        } else if (tokenAtual() == TokenType.OpAritSub) {
            consumirToken(TokenType.OpAritSub);
            analisarTermo();
            analisarContinuacaoExpressao();
        }
    }

    // Regra: Termo -> Fator ContinuacaoTermo
    public void analisarTermo() {
        analisarFator();
        analisarContinuacaoTermo();
    }

    // Regra: ContinuacaoTermo -> '*' Fator ContinuacaoTermo | '/' Fator ContinuacaoTermo | ε
    public void analisarContinuacaoTermo() {
        if (tokenAtual() == TokenType.OpAritMult) {
            consumirToken(TokenType.OpAritMult);
            analisarFator();
            analisarContinuacaoTermo();
        } else if (tokenAtual() == TokenType.OpAritDiv) {
            consumirToken(TokenType.OpAritDiv);
            analisarFator();
            analisarContinuacaoTermo();
        }
    }

    // Regra: Fator -> NUMINT | NUMREAL | VARIAVEL | '(' ExpressaoAritmetica ')'
    public void analisarFator() {
        switch (tokenAtual()) {
            case NumInt:
                consumirToken(TokenType.NumInt);
                break;
            case NumReal:
                consumirToken(TokenType.NumReal);
                break;
            case Var:
                consumirToken(TokenType.Var);
                break;
            case AbrePar:
                consumirToken(TokenType.AbrePar);
                analisarExpressaoAritmetica();
                consumirToken(TokenType.FechaPar);
                break;
            default:
                throw SintException.unexpectedToken(sequenciaDeTokens.get(ponteiro));
        }
    }

    // Regra: ExpressaoRelacional -> TermoRelacional ContinuacaoExprRelacional
    public void analisarExpressaoRelacional() {
        analisarTermoRelacional();
        analisarContinuacaoExprRelacional();
    }

    // Regra: ContinuacaoExprRelacional -> OperadorBooleano TermoRelacional ContinuacaoExprRelacional | ε
    public void analisarContinuacaoExprRelacional() {
        if (tokenAtual() == TokenType.OpBoolE || tokenAtual() == TokenType.OpBoolOu) {
            analisarOperadorBooleano();
            analisarTermoRelacional();
            analisarContinuacaoExprRelacional();
        }
    }

    // Regra: TermoRelacional -> ExpressaoAritmetica OP_REL ExpressaoAritmetica | '(' ExpressaoRelacional ')'
    public void analisarTermoRelacional() {
        if (tokenAtual() == TokenType.AbrePar) {
            consumirToken(TokenType.AbrePar);
            analisarExpressaoRelacional();
            consumirToken(TokenType.FechaPar);
        } else {
            analisarExpressaoAritmetica();
            if (eOperadorRelacional(tokenAtual())) {
                consumirToken(tokenAtual());
            } else {
                throw SintException.unexpectedToken(sequenciaDeTokens.get(ponteiro));
            }
            analisarExpressaoAritmetica();
        }
    }

    private boolean eOperadorRelacional(TokenType tipo) {
        return tipo == TokenType.OpRelIgual || tipo == TokenType.OpRelMaior ||
                tipo == TokenType.OpRelMenor || tipo == TokenType.OpRelMaiorIgual ||
                tipo == TokenType.OpRelMenorIgual || tipo == TokenType.OpRelDif;
    }

    // Regra: OperadorBooleano -> 'E' | 'OU'
    public void analisarOperadorBooleano() {
        if (tokenAtual() == TokenType.OpBoolE) {
            consumirToken(TokenType.OpBoolE);
        } else if (tokenAtual() == TokenType.OpBoolOu) {
            consumirToken(TokenType.OpBoolOu);
        }
    }

    // Regra: BlocoComandos -> Comando BlocoComandos | ε
    public void analisarBlocoComandos() {
        while (ponteiro < sequenciaDeTokens.size() && tokenAtual() != TokenType.PCFim && tokenAtual() != TokenType.EoF) {
            analisarComando();
        }
    }

    // Regra: Comando -> Atribuicao | Leitura | Escrita | EstruturaCondicional | LacoRepeticao | SubRotina
    public void analisarComando() {
        switch (tokenAtual()) {
            case Var:
                analisarAtribuicao();
                break;
            case PCLer:
                analisarLeitura();
                break;
            case PCImprimir:
                analisarEscrita();
                break;
            case PCSe:
                analisarEstruturaCondicional();
                break;
            case PCEnqto:
                analisarLacoRepeticao();
                break;
            case PCIni:
                analisarSubRotina();
                break;
            default:
                throw SintException.unexpectedToken(sequenciaDeTokens.get(ponteiro));
        }
    }

    // Regra: Atribuicao -> VARIAVEL ':=' ExpressaoAritmetica
    public void analisarAtribuicao() {
        consumirToken(TokenType.Var);
        consumirToken(TokenType.Atrib);
        analisarExpressaoAritmetica();
    }

    // Regra: Leitura -> 'LER' VARIAVEL
    public void analisarLeitura() {
        consumirToken(TokenType.PCLer);
        consumirToken(TokenType.Var);
    }

    // Regra: Escrita -> 'IMPRIMIR' (VARIAVEL | CADEIA)
    public void analisarEscrita() {
        consumirToken(TokenType.PCImprimir);
        if (tokenAtual() == TokenType.Var) {
            consumirToken(TokenType.Var);
        } else {
            consumirToken(TokenType.Cadeia);
        }
    }

    // Regra: EstruturaCondicional -> 'SE' ExpressaoRelacional 'ENTAO' Comando ClausulaSenao
    public void analisarEstruturaCondicional() {
        consumirToken(TokenType.PCSe);
        analisarExpressaoRelacional();
        consumirToken(TokenType.PCEntao);
        analisarComando();
        analisarClausulaSenao();
    }

    // Regra: ClausulaSenao -> 'SENAO' Comando | ε
    public void analisarClausulaSenao() {
        if (tokenAtual() == TokenType.PCSenao) {
            consumirToken(TokenType.PCSenao);
            analisarComando();
        }
    }

    // Regra: LacoRepeticao -> 'ENQTO' ExpressaoRelacional Comando
    public void analisarLacoRepeticao() {
        consumirToken(TokenType.PCEnqto);
        analisarExpressaoRelacional();
        analisarComando();
    }

    // Regra: SubRotina -> 'INICIO' BlocoComandos 'FINAL'
    public void analisarSubRotina() {
        consumirToken(TokenType.PCIni);
        analisarBlocoComandos();
        consumirToken(TokenType.PCFim);
    }
}