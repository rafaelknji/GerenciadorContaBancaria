package thread;

import exception.SaldoInsuficienteException;
import model.ContaConjunta;

/**
 * Runnable que executa várias operações de um titular sobre a MESMA conta conjunta
 */
public class OperacaoConjunta implements Runnable {

    public enum Tipo { DEPOSITO, SAQUE }

    private final ContaConjunta conta;
    private final String titular;
    private final Tipo tipo;
    private final int quantidade;
    private final double valor;
    private final boolean sincronizado;
    private final boolean verbose;

    private int sucessos = 0;
    private int falhas = 0;

    public OperacaoConjunta(ContaConjunta conta, String titular, Tipo tipo,
                            int quantidade, double valor, boolean sincronizado, boolean verbose) {
        this.conta = conta;
        this.titular = titular;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.valor = valor;
        this.sincronizado = sincronizado;
        this.verbose = verbose;
    }

    @Override
    public void run() {
        String nome = Thread.currentThread().getName();
        if (verbose) {
            System.out.println("  [" + nome + "] " + titular + " iniciou: " + tipo
                    + " de R$ " + String.format("%.2f", valor) + " x" + quantidade);
        }

        for (int i = 0; i < quantidade; i++) {
            try {
                if (tipo == Tipo.DEPOSITO) {
                    if (sincronizado) conta.depositar(valor);
                    else conta.depositarSemSincronizacao(valor);
                } else {
                    if (sincronizado) conta.sacar(valor);
                    else conta.sacarSemSincronizacao(valor);
                }
                sucessos++;
            } catch (SaldoInsuficienteException e) {
                falhas++;
                if (verbose) {
                    System.out.println("  [" + nome + "] " + titular + " -> saque negado: " + e.getMessage());
                }
            }
        }

        if (verbose) {
            System.out.println("  [" + nome + "] " + titular + " terminou (sucessos: " + sucessos
                    + ", falhas: " + falhas + ")");
        }
    }

    public int getSucessos() { return sucessos; }
    public int getFalhas() { return falhas; }
}