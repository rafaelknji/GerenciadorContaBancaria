package thread;
import exception.SaldoInsuficienteException;
import model.Conta;
import model.ContaCorrente;
import service.ContaService;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class Atendimento implements Runnable{
        public enum Operacao {
            CONSULTA_SALDO("Consulta de saldo"),
            DEPOSITO("Depósito"),
            SAQUE("Saque"),
            CONSULTA_DADOS("Consulta dos dados da conta");

            private final String descricao;

            Operacao(String descricao) {
                this.descricao = descricao;
            }

            public String getDescricao() {
                return descricao;
            }
        }

        private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
        private static final Random RANDOM = new Random();

        private final ContaService contaService;
        private final int numeroConta;
        private final Operacao operacao;
        private final double valor; // usado apenas em depósito e saque

        /** Construtor para operacoes q n usam consultas */
        public Atendimento(ContaService contaService, int numeroConta, Operacao operacao) {
            this(contaService, numeroConta, operacao, 0);
        }

        /** Construtor para operacoes com valor (depósito e saque). */
        public Atendimento(ContaService contaService, int numeroConta, Operacao operacao, double valor) {
            this.contaService = contaService;
            this.numeroConta = numeroConta;
            this.operacao = operacao;
            this.valor = valor;
        }

        @Override
        public void run() {
            String thread = Thread.currentThread().getName();

            log(thread, "INÍCIO  | Conta " + numeroConta + " | " + descricaoOperacao());

            try {
                // simula o tempo de atendimento (1 e 3 segundos)
                Thread.sleep(1000 + RANDOM.nextInt(2000));

                executarOperacao(thread);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log(thread, "INTERROMPIDO | Conta " + numeroConta + " | " + operacao.getDescricao());
                return;
            }

            log(thread, "TÉRMINO | Conta " + numeroConta + " | " + descricaoOperacao());
        }

        private void executarOperacao(String thread) {
            Conta buscada = contaService.buscarConta(numeroConta);

            if (buscada == null) {
                log(thread, "ERRO    | Conta " + numeroConta + " não encontrada.");
                return;
            }

            ContaCorrente conta = (ContaCorrente) buscada;

            switch (operacao) {
                case CONSULTA_SALDO ->
                        log(thread, "RESULTADO | Conta " + numeroConta
                                + " | Saldo: R$ " + String.format("%.2f", conta.getSaldo()));

                case CONSULTA_DADOS ->
                        log(thread, "RESULTADO | Conta " + numeroConta
                                + " | Titular: " + conta.getTitular()
                                + " | Saldo: R$ " + String.format("%.2f", conta.getSaldo()));

                case DEPOSITO -> {
                    contaService.depositar(conta, valor);
                    log(thread, "RESULTADO | Conta " + numeroConta
                            + " | Depósito de R$ " + String.format("%.2f", valor)
                            + " realizado. Novo saldo: R$ " + String.format("%.2f", conta.getSaldo()));
                }

                case SAQUE -> {
                    try {
                        contaService.sacar(conta, valor);
                        log(thread, "RESULTADO | Conta " + numeroConta
                                + " | Saque de R$ " + String.format("%.2f", valor)
                                + " realizado. Novo saldo: R$ " + String.format("%.2f", conta.getSaldo()));
                    } catch (SaldoInsuficienteException e) {
                        log(thread, "ERRO    | Conta " + numeroConta + " | Saque negado: " + e.getMessage());
                    }
                }
            }
        }

        private String descricaoOperacao() {
            if (operacao == Operacao.DEPOSITO || operacao == Operacao.SAQUE) {
                return operacao.getDescricao() + " de R$ " + String.format("%.2f", valor);
            }
            return operacao.getDescricao();
        }

        // println é uma única chamada, então cada mensagem sai inteira no console
        private void log(String thread, String mensagem) {
            System.out.println("[" + LocalTime.now().format(HORA) + "] [" + thread + "] " + mensagem);
        }
    }

