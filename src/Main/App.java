import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {
    static Scanner leitor = new Scanner(System.in);

    private final Agencia agencia = new Agencia();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Voo> voos = new ArrayList<>();
    private final List<Bilhete> bilhetesCriados = new ArrayList<>();
    private final List<Rota> rotasDisponiveis = new ArrayList<>();

    private void cabecalho() {
        System.out.println("\n=== XAVI - Sistema de Vendas ===");
    }

    public int MostrarMenu() {
        cabecalho();
        System.out.println("1. Cadastrar Cliente");
        System.out.println("2. Gerar lista de rotas");
        System.out.println("3. Cadastrar voos");
        System.out.println("4. Procurar voos");
        System.out.println("5. Criar bilhete");
        System.out.println("6. Comprar bilhete");
        System.out.println("7. Sair");
        System.out.println("8. Gerar bilhetes aleatorios");
        System.out.print("Selecione uma opção: ");
        return Integer.parseInt(leitor.nextLine().trim());
    }

    void cadastrarCliente() {
        System.out.print("Nome do cliente: ");
        String nome = leitor.nextLine().trim();
        System.out.print("Sobrenome do cliente: ");
        String sobrenome = leitor.nextLine().trim();

        try {
            Cliente cliente = new Cliente(nome, sobrenome);
            clientes.add(cliente);
            System.out.println("Cliente cadastrado com sucesso: " + cliente);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao cadastrar cliente: " + e.getMessage());
        }
    }

    // Gera (uma única vez) e lista todas as rotas possíveis.
    void gerarRotas() {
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
    }

    Rota escolherRota() {
        gerarRotas();

        System.out.print("Escolha o número da rota: ");
        int opcao = Integer.parseInt(leitor.nextLine().trim());
        if (opcao < 1 || opcao > rotasDisponiveis.size()) {
            throw new IllegalArgumentException(
                    "Opção inválida. Escolha um número entre 1 e " + rotasDisponiveis.size() + ".");
        }

        Rota rotaSelecionada = rotasDisponiveis.get(opcao - 1);
        System.out.println("Rota selecionada: " + rotaSelecionada.getRotaCompleta());
        return rotaSelecionada;
    }

    void cadastrarVoos() {
        Rota rota = escolherRota();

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
        double preco = Double.parseDouble(leitor.nextLine().trim().replace(',', '.'));
        if (preco <= 0) {
            throw new IllegalArgumentException("Preço inválido. Informe um valor maior que zero.");
        }

        Voo voo = new Voo(rota, data, preco);
        if (voos.contains(voo)) {
            throw new IllegalArgumentException("Já existe um voo cadastrado para essa rota nessa data.");
        }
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
        Cliente cliente = escolherCliente();
        if (cliente == null) {
            return;
        }

        List<Voo> escolhidos = new ArrayList<>();
        List<Voo> candidatos = new ArrayList<>();

        while (true) {
            candidatos.clear();
            for (Voo voo : voos) {
                if (voo.temVagas() && !escolhidos.contains(voo)) {
                    candidatos.add(voo);
                }
            }

            if (candidatos.isEmpty()) {
                System.out.println(escolhidos.isEmpty()
                        ? "Nenhum voo disponível. Cadastre voos primeiro."
                        : "Não há mais voos disponíveis para adicionar.");
                break;
            }

            System.out.println("\nVoos disponíveis:");
            for (int i = 0; i < candidatos.size(); i++) {
                Voo v = candidatos.get(i);
                System.out.println((i + 1) + ". " + v.getOrigem().getNome() + " -> "
                        + v.getDestino().getNome() + " | " + v);
            }

            System.out.print("Escolha o número do voo para adicionar (0 para finalizar): ");
            int opcao = Integer.parseInt(leitor.nextLine().trim());
            if (opcao == 0) {
                break;
            }
            if (opcao < 1 || opcao > candidatos.size()) {
                System.out.println("Opção inválida.");
                continue;
            }

            Voo escolhido = candidatos.get(opcao - 1);
            List<Voo> tentativa = new ArrayList<>(escolhidos);
            tentativa.add(escolhido);

            if (agencia.gerarBilhete(cliente, tentativa) == null) {
                System.out.println("Voo incompatível: a origem deve ser o destino do voo anterior "
                        + "e a data deve ser a mesma ou o dia seguinte.");
            } else {
                escolhidos.add(escolhido);
                System.out.println("Voo adicionado ao bilhete.");
            }
        }

        Bilhete bilhete = agencia.gerarBilhete(cliente, escolhidos);
        if (bilhete == null) {
            System.out.println("Nenhum bilhete foi criado.");
            return;
        }

        bilhetesCriados.add(bilhete);
        System.out.println("Bilhete criado com sucesso: " + bilhete);
    }

    void comprarBilhete() {
        Cliente cliente = escolherCliente();
        if (cliente == null) {
            return;
        }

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
void gerarBilhetesAleatorios() {

    GeradorBilhetes gerador = new GeradorBilhetes();

    bilhetesCriados.addAll(
            gerador.gerarBilhetes(clientes, voos));

    System.out.println("1000 bilhetes gerados com sucesso!");
}
    public void executar() {
        int opcao = 0;
        while (opcao != 7) {
            try {
                opcao = MostrarMenu();
                switch (opcao) {
                    case 1: cadastrarCliente(); break;
                    case 2: gerarRotas(); break;
                    case 3: cadastrarVoos(); break;
                    case 4: procurarVoos(); break;
                    case 5: criarBilhete(); break;
                    case 6: comprarBilhete(); break;
                    case 7: System.out.println("Encerrando o sistema. Até logo!"); break;
                    case 8: gerarBilhetesAleatorios();  break;
                    default: System.out.println("Opção inválida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número válido.");
                opcao = 0;
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato AAAA-MM-DD.");
                opcao = 0;
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
                opcao = 0;
            }
        }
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