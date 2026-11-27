import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {
    static Scanner leitor = new Scanner(System.in);
    private final List<Voo> voos = new ArrayList<>();
    private List<Rota> rotasDisponiveis = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Bilhete> bilhetesCriados = new ArrayList<>();
    private final Agencia agencia = new Agencia();

    private void cabecalho() {
        System.out.println("=== XAVI - Sistema de Vendas ===");
    }

    public int MostrarMenu() {
        cabecalho();
        System.out.println("1. Cadastrar Cliente");
        System.out.println("2. Gerar lista de rotas");
        System.out.println("4. Cadastrar voos");
        System.out.println("5. Procurar voos");
        System.out.println("6. Criar bilhete");
        System.out.println("7. Comprar bilhete");
        System.out.println("8. Sair");
        System.out.print("Selecione uma opção: ");
        return Integer.parseInt(leitor.nextLine());
    }

    void cadastrarCliente() {
    }

    Rota gerarRotas() {
        if (rotasDisponiveis.isEmpty()) {
            for (Cidade origem : Rota.cidadesAtendidas()) {
                for (Cidade destino : Rota.cidadesAtendidas()) {
                    if (origem != destino) {
                        rotasDisponiveis.add(Rota.criarRota(origem, destino));
                    }
                }
            }
        }

        System.out.println("\nRotas disponíveis:");
        for (int i = 0; i < rotasDisponiveis.size(); i++) {
            Rota rota = rotasDisponiveis.get(i);
            System.out.println((i + 1) + ". " + rota.getRotaCompleta()
                    + " (código: " + rota.getCodigo() + ")");
        }

        System.out.print("Escolha o número da rota: ");
        int opcao = Integer.parseInt(leitor.nextLine().trim());
        if (opcao < 1 || opcao > rotasDisponiveis.size()) {
            throw new IllegalArgumentException("Opção inválida. Escolha um número entre 1 e " + rotasDisponiveis.size() + ".");
        }

        Rota rotaSelecionada = rotasDisponiveis.get(opcao - 1);
        System.out.println("Rota selecionada: " + rotaSelecionada.getRotaCompleta());
        return rotaSelecionada;
    }

    void cadastrarVoos() {
        Rota rota = gerarRotas();

        System.out.print("Data do voo (AAAA-MM-DD): ");
        String dataInformada = leitor.nextLine().trim();
        if (!dataInformada.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("Data inválida. Informe a data no formato AAAA-MM-DD.");
        }
        LocalDate data = LocalDate.parse(dataInformada);
        if (data.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Não é possível cadastrar um voo para uma data passada.");
        }

        System.out.print("Preço base do voo: R$ ");
        double preco = leitor.nextDouble();
        leitor.nextLine();

        if (preco <= 0) {
            throw new IllegalArgumentException("Preço inválido. Informe um valor maior que zero.");
        }

        Voo voo = new Voo(rota, data, preco);
        voos.add(voo);
        System.out.println("Voo cadastrado com sucesso: " + voo);
    }

    void procurarVoos() {
    }

    void criarBilhete() {
    }

    void comprarBilhete() {
        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado. Cadastre um cliente primeiro.");
            return;
        }

        System.out.println("\nClientes cadastrados:");
        for (int i = 0; i < clientes.size(); i++) {
            Cliente cliente = clientes.get(i);
            System.out.println((i + 1) + ". " + cliente.getNome() + " " + cliente.getSobrenome()
                    + " (registro: " + cliente.getNumeroRegistro() + ")");
        }

        System.out.print("Escolha o número do cliente: ");
        int opcaoCliente = Integer.parseInt(leitor.nextLine().trim());
        if (opcaoCliente < 1 || opcaoCliente > clientes.size()) {
            System.out.println("Opção inválida. Escolha um número entre 1 e " + clientes.size() + ".");
            return;
        }
        Cliente cliente = clientes.get(opcaoCliente - 1);

        // Apenas bilhetes criados para este cliente e ainda não comprados.
        List<Bilhete> bilhetesDoCliente = new ArrayList<>();
        for (Bilhete bilhete : bilhetesCriados) {
            if (bilhete.getCliente().equals(cliente)) {
                bilhetesDoCliente.add(bilhete);
            }
        }

        if (bilhetesDoCliente.isEmpty()) {
            System.out.println("Nenhum bilhete pendente para " + cliente.getNome() + ". Crie um bilhete primeiro.");
            return;
        }

        System.out.println("\nBilhetes disponíveis para compra:");
        for (int i = 0; i < bilhetesDoCliente.size(); i++) {
            System.out.println((i + 1) + ". " + bilhetesDoCliente.get(i));
        }

        System.out.print("Escolha o número do bilhete: ");
        int opcaoBilhete = Integer.parseInt(leitor.nextLine().trim());
        if (opcaoBilhete < 1 || opcaoBilhete > bilhetesDoCliente.size()) {
            System.out.println("Opção inválida. Escolha um número entre 1 e " + bilhetesDoCliente.size() + ".");
            return;
        }
        Bilhete bilhete = bilhetesDoCliente.get(opcaoBilhete - 1);

        System.out.print("Confirmar compra por R$ " + bilhete.calcularPrecoVenda() + "? (S/N): ");
        String confirmacao = leitor.nextLine().trim();
        if (!confirmacao.equalsIgnoreCase("S")) {
            System.out.println("Compra cancelada.");
            return;
        }

        // Agencia valida vagas, reserva uma vaga em cada voo e registra no histórico do cliente.
        if (agencia.venderBilhete(bilhete)) {
            bilhetesCriados.remove(bilhete);
            System.out.println("Compra realizada com sucesso: " + bilhete);
            System.out.println(cliente);
        } else {
            System.out.println("Não foi possível concluir a compra: algum voo do bilhete está sem vagas.");
        }
    }

    public static void main(String[] args) {
    }
}
