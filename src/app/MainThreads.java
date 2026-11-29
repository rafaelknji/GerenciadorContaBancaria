package app;

import model.ContaCorrente;
import service.ContaService;
import thread.Atendimento;
import thread.Atendimento.Operacao;
import java.util.List;

public class MainThreads {
    public static void main(String[] args) {

        ContaService contaService = new ContaService();

        List<ContaCorrente> contas = contaService.getContas();

        if (contas.isEmpty()) {
            System.out.println("Nenhuma conta encontrada no banco. Cadastre contas antes de executar.");
            return;
        }

        System.out.println("Contas encontradas no banco: " + contas.size());
        for (ContaCorrente c : contas) {
            System.out.println(" - " + c.getNumero() + " | " + c.getTitular() + " | R$ " + c.getSaldo());
        }

        // se houver menos de 4 contas, reaproveita as existentes
        int n1 = contas.get(0).getNumero();
        int n2 = contas.get(1 % contas.size()).getNumero();
        int n3 = contas.get(2 % contas.size()).getNumero();
        int n4 = contas.get(3 % contas.size()).getNumero();

        Thread t1 = new Thread(new Atendimento(contaService, n1, Operacao.CONSULTA_SALDO), "Atendimento-1");
        Thread t2 = new Thread(new Atendimento(contaService, n2, Operacao.DEPOSITO, 500.0), "Atendimento-2");
        Thread t3 = new Thread(new Atendimento(contaService, n3, Operacao.SAQUE, 200.0), "Atendimento-3");
        Thread t4 = new Thread(new Atendimento(contaService, n4, Operacao.CONSULTA_DADOS), "Atendimento-4");

        System.out.println("=== Iniciando atendimentos ===");

        t1.start();
        t2.start();
        t3.start();
        t4.start();

        try {
            t1.join();
            t2.join();
            t3.join();
            t4.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Thread principal interrompida enquanto aguardava os atendimentos.");
        }

        System.out.println("=== Todos os atendimentos foram concluídos! ===");
    }
}
