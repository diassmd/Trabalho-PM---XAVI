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
        if (voos.isEmpty()) {
            System.out.println("Nenhum voo cadastrado.");
            return;
        }

        List<Cidade> cidades = Rota.cidadesAtendidas();

        System.out.println("\nCidades atendidas:");

        for (int i = 0; i < cidades.size(); i++) {
            System.out.println((i + 1) + ". " + cidades.get(i).getNome());
        }

        System.out.print("Escolha a cidade de origem: ");
        int origem = Integer.parseInt(leitor.nextLine());

        System.out.print("Escolha a cidade de destino: ");
        int destino = Integer.parseInt(leitor.nextLine());

        if (origem < 1 || origem > cidades.size()
                || destino < 1 || destino > cidades.size()) {
            System.out.println("Cidade inválida.");
            return;
        }

        if (origem == destino) {
            System.out.println("Origem e destino devem ser diferentes.");
            return;
        }

        Cidade cidadeOrigem = cidades.get(origem - 1);
        Cidade cidadeDestino = cidades.get(destino - 1);

        System.out.print("Data do voo (AAAA-MM-DD): ");
        LocalDate data = LocalDate.parse(leitor.nextLine().trim());

        if (data.isBefore(LocalDate.now())) {
            System.out.println("Não é possível procurar voos em datas passadas.");
            return;
        }

        boolean encontrado = false;

        System.out.println("\nVoos disponíveis:");

        for (Voo voo : voos) {
            if (voo.getOrigem().equals(cidadeOrigem)
                    && voo.getDestino().equals(cidadeDestino)
                    && voo.getData().equals(data)
                    && voo.temVagas()) {

                System.out.println(voo);
                encontrado = true;
            }
        }

        if (!encontrado) {
            System.out.println("Nenhum voo disponível para os critérios informados.");
        }
    }

    void criarBilhete() {
    }

    void comprarBilhete() {
    }

    public static void main(String[] args) {
        App app = new App();
        int opcao = 0;

        do {
            try {
                opcao = app.MostrarMenu();

                switch (opcao) {
                    case 1:
                        app.cadastrarCliente();
                        break;

                    case 2:
                        app.gerarRotas();
                        break;

                    case 4:
                        app.cadastrarVoos();
                        break;

                    case 5:
                        app.procurarVoos();
                        break;

                    case 6:
                        app.criarBilhete();
                        break;

                    case 7:
                        app.comprarBilhete();
                        break;

                    case 8:
                        System.out.println("Encerrando o sistema...");
                        break;

                    default:
                        System.out.println("Opção inválida.");
                        break;
                }

            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());

                if (!leitor.hasNextLine()) {
                    break;
                }

                if (e instanceof java.util.InputMismatchException) {
                    leitor.nextLine();
                }
            }

            System.out.println();

        } while (opcao != 8);

        leitor.close();
    }
}