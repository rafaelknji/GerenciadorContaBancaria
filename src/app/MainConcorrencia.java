package app;

import model.ContaConjunta;
import thread.OperacaoConjunta;
import thread.OperacaoConjunta.Tipo;


public class MainConcorrencia {

    private static final int RODADAS = 5;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("##################################################################");
        System.out.println("# CENÁRIO 1 - Muitos depósitos e saques simultâneos (perda de atualização)");
        System.out.println("##################################################################");
        System.out.println("Conta conjunta Kenji & Rafael | saldo inicial R$ 10000,00");
        System.out.println("  Thread Kenji  : 1000 depósitos de R$ 10,00  (+10000)");
        System.out.println("  Thread Rafael : 1000 depósitos de R$ 10,00  (+10000)");
        System.out.println("  Thread Kenji2 : 1000 saques    de R$  5,00  ( -5000)");
        System.out.println("  Saldo esperado: R$ 25000,00\n");

        System.out.println(">>> SEM synchronized");
        int incorretasSem = cenario1(false);

        System.out.println("\n>>> COM synchronized");
        int incorretasCom = cenario1(true);

        System.out.println("\nResumo cenário 1: rodadas incorretas SEM sync = " + incorretasSem + "/" + RODADAS
                + " | COM sync = " + incorretasCom + "/" + RODADAS);

        System.out.println("\n##################################################################");
        System.out.println("# CENÁRIO 2 - Dois titulares sacam o saldo inteiro ao mesmo tempo");
        System.out.println("##################################################################");
        System.out.println("Saldo inicial R$ 100,00 | Kenji e Rafael tentam sacar R$ 100,00 cada\n");

        System.out.println(">>> SEM synchronized");
        cenario2(false);

        System.out.println("\n>>> COM synchronized");
        cenario2(true);

        System.out.println("\n=== Testes concluídos! ===");
    }

    private static int cenario1(boolean sincronizado) throws InterruptedException {
        double esperado = 25000.0;
        int incorretas = 0;

        for (int r = 1; r <= RODADAS; r++) {
            ContaConjunta conta = new ContaConjunta("Kenji", "Rafael", 100, 10000.0);

            Thread t1 = new Thread(new OperacaoConjunta(conta, "Kenji", Tipo.DEPOSITO, 1000, 10.0, sincronizado, false), "Kenji-deposito");
            Thread t2 = new Thread(new OperacaoConjunta(conta, "Rafael", Tipo.DEPOSITO, 1000, 10.0, sincronizado, false), "Rafael-deposito");
            Thread t3 = new Thread(new OperacaoConjunta(conta, "Kenji", Tipo.SAQUE, 1000, 5.0, sincronizado, false), "Kenji-saque");

            t1.start(); t2.start(); t3.start();
            t1.join(); t2.join(); t3.join();

            double obtido = conta.getSaldo();
            boolean ok = obtido == esperado;
            if (!ok) incorretas++;

            System.out.printf("  Rodada %d | esperado: R$ %.2f | obtido: R$ %.2f | diferença: R$ %.2f | %s%n",
                    r, esperado, obtido, obtido - esperado, ok ? "CORRETO" : "INCONSISTENTE");
        }
        return incorretas;
    }

    private static void cenario2(boolean sincronizado) throws InterruptedException {
        ContaConjunta conta = new ContaConjunta("Kenji", "Rafael", 101, 100.0);
        conta.setPausaMs(100); // simula o tempo de processamento do saque

        OperacaoConjunta o1 = new OperacaoConjunta(conta, "Kenji", Tipo.SAQUE, 1, 100.0, sincronizado, true);
        OperacaoConjunta o2 = new OperacaoConjunta(conta, "Rafael", Tipo.SAQUE, 1, 100.0, sincronizado, true);

        Thread t1 = new Thread(o1, "Thread-Kenji");
        Thread t2 = new Thread(o2, "Thread-Rafael");

        t1.start(); t2.start();
        t1.join(); t2.join();

        int saquesAprovados = o1.getSucessos() + o2.getSucessos();
        System.out.printf("  Saques aprovados: %d | Saldo final: R$ %.2f -> %s%n",
                saquesAprovados, conta.getSaldo(),
                conta.getSaldo() < 0 ? "INCONSISTENTE (saldo negativo!)" : "CORRETO");
    }
}