import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {
    static Scanner leitor = new Scanner(System.in);
    private final List<Voo> voos = new ArrayList<>();
    private List<Rota> rotasDisponiveis = new ArrayList<>();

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
        String nome = lerTexto("Nome: ");
        String sobrenome = lerTexto("Sobrenome: ");
        int registro = lerInteiro("Número de registro: ");
        if (nome.isBlank() || sobrenome.isBlank() || registro <= 0) {
            saida.println("Dados inválidos.");
            return;
        }
        for (Cliente cliente : clientes) {
            if (cliente.getNumeroRegistro() == registro) {
                saida.println("Já existe cliente com esse registro.");
                return;
            }
        }
        clientes.add(new Cliente(nome, sobrenome, registro));
        saida.println("Cliente cadastrado.");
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
    }

    public static void main(String[] args) {
    }
}
