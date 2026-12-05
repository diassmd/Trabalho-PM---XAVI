import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {
    static Scanner leitor = new Scanner(System.in);
    private final List<Voo> voos = new ArrayList<>();
    private List<Rota> rotasDisponiveis = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();
    private final Relatorios relatorios = new Relatorios(clientes);

    private void cabecalho() {
        System.out.println("=== XAVI - Sistema de Vendas ===");
    }

    public int MostrarMenu() {
        cabecalho();
        System.out.println("1. Cadastrar Cliente");
        System.out.println("2. Gerar lista de rotas");
        System.out.println("3. Relatórios");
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
    }

    void menuRelatorios() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n=== Relatórios ===");
            System.out.println("1. Os 5 clientes com maior gasto");
            System.out.println("2. Total vendido por cidade de origem");
            System.out.println("3. Bilhetes chegando a uma cidade em uma data");
            System.out.println("4. Maior valor vendido entre duas datas");
            System.out.println("0. Voltar");
            System.out.print("Selecione uma opção: ");
            try {
                opcao = Integer.parseInt(leitor.nextLine().trim());
                System.out.println();
                switch (opcao) {
                    case 1 -> System.out.print(relatorios.relatorioClientesComMaiorGasto());
                    case 2 -> System.out.print(relatorios.relatorioTotalPorOrigem(lerCidade("origem")));
                    case 3 -> {
                        Cidade destino = lerCidade("destino");
                        LocalDate data = lerData("Data de chegada (AAAA-MM-DD): ");
                        System.out.print(relatorios.relatorioBilhetesChegando(destino, data));
                    }
                    case 4 -> {
                        LocalDate primeira = lerData("Primeira data (AAAA-MM-DD): ");
                        LocalDate segunda = lerData("Segunda data (AAAA-MM-DD): ");
                        System.out.print(relatorios.relatorioMaiorVenda(primeira, segunda));
                    }
                    case 0 -> { }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (NumberFormatException e) {
                opcao = -1;
                System.out.println("Informe apenas números.");
            } catch (IllegalArgumentException | DateTimeException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private Cidade lerCidade(String papel) {
        List<Cidade> cidades = Rota.cidadesAtendidas();
        System.out.println("Cidades atendidas:");
        for (int i = 0; i < cidades.size(); i++) {
            System.out.println((i + 1) + ". " + cidades.get(i).getNome());
        }
        System.out.print("Escolha a cidade de " + papel + ": ");
        int opcao = Integer.parseInt(leitor.nextLine().trim());
        if (opcao < 1 || opcao > cidades.size()) {
            throw new IllegalArgumentException("Opção inválida. Escolha um número entre 1 e " + cidades.size() + ".");
        }
        return cidades.get(opcao - 1);
    }

    private LocalDate lerData(String mensagem) {
        System.out.print(mensagem);
        String informada = leitor.nextLine().trim();
        if (!informada.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("Data inválida. Informe a data no formato AAAA-MM-DD.");
        }
        return LocalDate.parse(informada);
    }

    public static void main(String[] args) {
    }
}
