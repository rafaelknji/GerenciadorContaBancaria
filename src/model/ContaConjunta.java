package model;
import exception.SaldoInsuficienteException;


public class ContaConjunta extends Conta {

    private final String titular2;
    private int pausaMs = 0; // 0 = apenas Thread.yield()

    public ContaConjunta(String titular1, String titular2, int numero, double saldo) {
        super(titular1, numero, saldo);
        this.titular2 = titular2;
    }

    public String getTitular1() {
        return getTitular();
    }

    public String getTitular2() {
        return titular2;
    }

    public void setPausaMs(int pausaMs) {
        this.pausaMs = pausaMs;
    }

    // SEM SINCRONIZACAO (condição de corrida)

    public void depositarSemSincronizacao(double valor) {
        if (valor <= 0) {
            return;
        }
        double saldoLido = getSaldo();      // leitura
        pausar();                           // outra thread pode alterar o saldo aqui
        setSaldo(saldoLido + valor);        // grava com base em um valor possivelmente velho
    }

    public void sacarSemSincronizacao(double valor) throws SaldoInsuficienteException {
        if (valor <= 0) {
            throw new SaldoInsuficienteException("O valor de saque deve ser positivo!");
        }
        double saldoLido = getSaldo();      // verifica
        if (valor > saldoLido) {
            throw new SaldoInsuficienteException("Saldo insuficiente!");
        }
        pausar();                           // outra thread pode sacar nesse intervalo
        setSaldo(getSaldo() - valor);       // debita mesmo que o saldo já tenha mudado
    }

    //COM SINCRONIZACAO (synchronized)

    @Override
    public synchronized void depositar(double valor) {
        depositarSemSincronizacao(valor);
    }

    @Override
    public synchronized void sacar(double valor) throws SaldoInsuficienteException {
        sacarSemSincronizacao(valor);
    }

    private void pausar() {
        try {
            if (pausaMs > 0) {
                Thread.sleep(pausaMs);
            } else {
                Thread.yield();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}