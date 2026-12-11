import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;

public class App {

    private static final int LIMITE_LISTAGEM = 20;

    private final Scanner leitor;
    private final Agencia agencia = new Agencia();
    private final GeradorVoos geradorVoos = new GeradorVoos();
    private final GeradorBilhetes geradorBilhetes = new GeradorBilhetes();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Voo> voos = new ArrayList<>();
    private final List<Bilhete> bilhetesCriados = new ArrayList<>();
    private final List<Rota> rotasDisponiveis = new ArrayList<>();
    private final Relatorios relatorios = new Relatorios(clientes);

    public App(Scanner leitor) {
        this.leitor = leitor;
    }

    public int mostrarMenu() {
        System.out.println("\n=== XAVI - Sistema de Vendas ===");
        System.out.println("1. Cadastrar cliente");
        System.out.println("2. Gerar lista de rotas");
        System.out.println("3. Cadastrar voo");
        System.out.println("4. Gerar voos automaticamente");
        System.out.println("5. Procurar voos");
        System.out.println("6. Criar bilhete");
        System.out.println("7. Comprar bilhete");
        System.out.println("8. Gerar bilhetes aleatórios");
        System.out.println("9. Relatórios");
        System.out.println("0. Sair");
        return lerInteiro("Selecione uma opção: ");
    }

    void cadastrarCliente() {
        System.out.print("Nome do cliente: ");
        String nome = leitor.nextLine().trim();
        System.out.print("Sobrenome do cliente: ");
        String sobrenome = leitor.nextLine().trim();

        System.out.println("Perfil do cliente:");
        System.out.println("1. Regular");
        System.out.println("2. Funcionário");
        System.out.println("3. Parente de primeiro grau de funcionário");
        IPerfil perfil;
        switch (lerInteiro("Escolha o perfil: ")) {
            case 1 -> perfil = new ClienteRegular();
            case 2 -> perfil = new Funcionario();
            case 3 -> perfil = new Parente();
            default -> throw new IllegalArgumentException("Perfil inválido.");
        }

        Cliente cliente = new Cliente(nome, sobrenome, perfil);
        clientes.add(cliente);
        System.out.println("Cliente cadastrado com sucesso: " + cliente);
    }

    private void garantirRotas() {
        if (rotasDisponiveis.isEmpty()) {
            for (Cidade origem : Rota.cidadesAtendidas()) {
                for (Cidade destino : Rota.cidadesAtendidas()) {
                    if (origem != destino) {
                        rotasDisponiveis.add(Rota.criarRota(origem, destino));
                    }
                }
            }
        }
    }

    void gerarRotas() {
        garantirRotas();
        System.out.println("\nRotas disponíveis:");
        for (int i = 0; i < rotasDisponiveis.size(); i++) {
            Rota rota = rotasDisponiveis.get(i);
            System.out.println((i + 1) + ". " + rota.getRotaCompleta()
                    + " (código: " + rota.getCodigo() + ")");
        }
    }

    private Rota escolherRota() {
        gerarRotas();
        int opcao = lerInteiro("Escolha o número da rota: ");
        if (opcao < 1 || opcao > rotasDisponiveis.size()) {
            throw new IllegalArgumentException(
                    "Opção inválida. Escolha um número entre 1 e " + rotasDisponiveis.size() + ".");
        }
        Rota rota = rotasDisponiveis.get(opcao - 1);
        System.out.println("Rota selecionada: " + rota.getRotaCompleta());
        return rota;
    }

    void cadastrarVoos() {
        Rota rota = escolherRota();
        LocalDate data = lerData("Data do voo (AAAA-MM-DD): ");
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

    void gerarVoosAutomaticamente() {
        garantirRotas();
        List<Voo> gerados = geradorVoos.gerarVoos(rotasDisponiveis, LocalDate.now());
        Set<Voo> existentes = new HashSet<>(voos);
        int adicionados = 0;
        for (Voo voo : gerados) {
            if (existentes.add(voo)) {
                voos.add(voo);
                adicionados++;
            }
        }
        System.out.println(adicionados + " voos gerados para os próximos "
                + GeradorVoos.DIAS_PERIODO + " dias em " + GeradorVoos.NUMERO_ROTAS + " rotas.");
    }

    private List<Voo> buscarVoos(Cidade origem, Cidade destino, LocalDate data) {
        List<Voo> encontrados = new ArrayList<>();
        for (Voo voo : voos) {
            if (voo.getOrigem() == origem && voo.getDestino() == destino
                    && voo.getData().equals(data) && voo.temVagas()) {
                encontrados.add(voo);
            }
        }
        return encontrados;
    }

    private List<Voo> buscarVoosCompativeis(Voo ultimo, List<Voo> jaEscolhidos) {
        List<Voo> compativeis = new ArrayList<>();
        for (Voo voo : voos) {
            boolean mesmaOrigem = voo.getOrigem() == ultimo.getDestino();
            boolean dataCompativel = voo.getData().equals(ultimo.getData())
                    || voo.getData().equals(ultimo.getData().plusDays(1));
            if (mesmaOrigem && dataCompativel && voo.temVagas() && !jaEscolhidos.contains(voo)) {
                compativeis.add(voo);
            }
        }
        compativeis.sort(Comparator.comparing(Voo::getData).thenComparing(Voo::getCodigo));
        return compativeis;
    }

    void procurarVoos() {
        if (voos.isEmpty()) {
            System.out.println("Nenhum voo cadastrado.");
            return;
        }

        Cidade origem = lerCidade("origem");
        Cidade destino = lerCidade("destino");
        if (origem == destino) {
            System.out.println("Origem e destino devem ser diferentes.");
            return;
        }

        LocalDate data = lerData("Data do voo (AAAA-MM-DD): ");
        if (data.isBefore(LocalDate.now())) {
            System.out.println("Não é possível procurar voos em datas passadas.");
            return;
        }

        List<Voo> encontrados = buscarVoos(origem, destino, data);
        if (encontrados.isEmpty()) {
            System.out.println("Nenhum voo disponível para os critérios informados.");
            return;
        }
        System.out.println("\nVoos disponíveis:");
        for (Voo voo : encontrados) {
            System.out.println(voo);
        }
    }

    private Cliente escolherCliente() {
        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado. Cadastre um cliente primeiro.");
            return null;
        }

        System.out.println("\nClientes cadastrados:");
        for (int i = 0; i < clientes.size(); i++) {
            Cliente c = clientes.get(i);
            System.out.println((i + 1) + ". " + c.getNome() + " " + c.getSobrenome()
                    + " (registro: " + c.getNumeroRegistro() + ", perfil: " + c.getNomePerfil() + ")");
        }

        int opcao = lerInteiro("Escolha o número do cliente: ");
        if (opcao < 1 || opcao > clientes.size()) {
            System.out.println("Opção inválida. Escolha um número entre 1 e " + clientes.size() + ".");
            return null;
        }
        return clientes.get(opcao - 1);
    }

    private Voo escolherVoo(List<Voo> opcoes, String mensagem) {
        System.out.println("\nVoos disponíveis:");
        for (int i = 0; i < opcoes.size(); i++) {
            Voo voo = opcoes.get(i);
            System.out.println((i + 1) + ". " + voo.getRota().getRotaCompleta() + " | " + voo);
        }
        int opcao = lerInteiro(mensagem);
        if (opcao == 0) {
            return null;
        }
        if (opcao < 1 || opcao > opcoes.size()) {
            System.out.println("Opção inválida.");
            return null;
        }
        return opcoes.get(opcao - 1);
    }

    void criarBilhete() {
        Cliente cliente = escolherCliente();
        if (cliente == null) {
            return;
        }
        if (voos.isEmpty()) {
            System.out.println("Nenhum voo disponível. Cadastre ou gere voos primeiro.");
            return;
        }

        System.out.println("Tipo de bilhete:");
        System.out.println("1. Regular");
        System.out.println("2. Promo (até 2 voos, 20% de desconto)");
        int tipo = lerInteiro("Escolha o tipo: ");
        Bilhete bilhete;
        switch (tipo) {
            case 1 -> bilhete = new BilheteRegular(cliente);
            case 2 -> bilhete = new BilhetePromo(cliente);
            default -> throw new IllegalArgumentException("Tipo de bilhete inválido.");
        }

        List<Voo> escolhidos = new ArrayList<>();

        Cidade origem = lerCidade("origem");
        Cidade destino = lerCidade("destino");
        if (origem == destino) {
            System.out.println("Origem e destino devem ser diferentes.");
            return;
        }
        LocalDate data = lerData("Data do voo (AAAA-MM-DD): ");
        if (data.isBefore(LocalDate.now())) {
            System.out.println("Não é possível criar bilhete com data passada.");
            return;
        }

        List<Voo> candidatos = buscarVoos(origem, destino, data);
        while (true) {
            if (candidatos.isEmpty()) {
                System.out.println(escolhidos.isEmpty()
                        ? "Nenhum voo disponível para os critérios informados."
                        : "Não há mais voos compatíveis disponíveis para adicionar.");
                break;
            }

            Voo escolhido = escolherVoo(candidatos, escolhidos.isEmpty()
                    ? "Escolha o número do voo (0 para cancelar): "
                    : "Escolha o número do voo para adicionar (0 para finalizar): ");
            if (escolhido == null) {
                break;
            }

            if (!bilhete.adicionarVoo(escolhido)) {
                System.out.println("Não foi possível adicionar esse voo ao bilhete.");
                break;
            }
            escolhidos.add(escolhido);
            System.out.println("Voo adicionado ao bilhete.");

            if (!bilhete.aceitaMaisVoos()) {
                System.out.println("Limite de voos do bilhete atingido.");
                break;
            }
            candidatos = buscarVoosCompativeis(escolhido, escolhidos);
        }

        if (escolhidos.isEmpty()) {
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

        int exibidos = Math.min(LIMITE_LISTAGEM, bilhetesDoCliente.size());
        System.out.println("\nBilhetes disponíveis para compra:");
        for (int i = 0; i < exibidos; i++) {
            System.out.println((i + 1) + ". " + bilhetesDoCliente.get(i));
        }
        if (exibidos < bilhetesDoCliente.size()) {
            System.out.println("... e mais " + (bilhetesDoCliente.size() - exibidos) + " bilhete(s).");
        }

        int opcaoBilhete = lerInteiro("Escolha o número do bilhete: ");
        if (opcaoBilhete < 1 || opcaoBilhete > exibidos) {
            System.out.println("Opção inválida. Escolha um número entre 1 e " + exibidos + ".");
            return;
        }
        Bilhete bilhete = bilhetesDoCliente.get(opcaoBilhete - 1);

        double desconto = bilhete.getDescontoPerfil();
        if (desconto > 0) {
            System.out.println("Desconto de perfil aplicado: " + Math.round(desconto * 100) + "%");
        }
        System.out.print("Confirmar compra por " + Moeda.formatar(bilhete.calcularPrecoVenda()) + "? (S/N): ");
        String confirmacao = leitor.nextLine().trim();
        if (!confirmacao.equalsIgnoreCase("S")) {
            System.out.println("Compra cancelada.");
            return;
        }

        if (agencia.venderBilhete(bilhete)) {
            bilhetesCriados.remove(bilhete);
            System.out.println("Compra realizada com sucesso: " + bilhete);
            System.out.println(cliente);
        } else {
            System.out.println("Não foi possível concluir a compra: algum voo do bilhete está sem vagas.");
        }
    }

    void gerarBilhetesAleatorios() {
        List<Bilhete> gerados = geradorBilhetes.gerarBilhetes(clientes, voos);
        bilhetesCriados.addAll(gerados);
        System.out.println(gerados.size() + " bilhetes gerados com sucesso!");

        System.out.print("Vender todos os bilhetes gerados agora? (S/N): ");
        if (!leitor.nextLine().trim().equalsIgnoreCase("S")) {
            return;
        }

        int vendidos = 0;
        for (Bilhete bilhete : gerados) {
            if (agencia.venderBilhete(bilhete)) {
                bilhetesCriados.remove(bilhete);
                vendidos++;
            }
        }
        System.out.println(vendidos + " de " + gerados.size() + " bilhetes vendidos.");
    }

    void menuRelatorios() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n=== Relatórios ===");
            System.out.println("1. Dados de um cliente");
            System.out.println("2. Bilhetes vendidos a partir de uma origem");
            System.out.println("3. Total arrecadado e comissão da agência");
            System.out.println("4. Os 5 clientes com maior gasto");
            System.out.println("5. Total vendido por cidade de origem");
            System.out.println("6. Bilhetes chegando a uma cidade em uma data");
            System.out.println("7. Maior valor vendido entre duas datas");
            System.out.println("0. Voltar");
            try {
                opcao = lerInteiro("Selecione uma opção: ");
                System.out.println();
                switch (opcao) {
                    case 1 -> {
                        Cliente cliente = escolherCliente();
                        if (cliente != null) {
                            System.out.print(relatorios.relatorioCliente(cliente));
                        }
                    }
                    case 2 -> System.out.print(relatorios.relatorioBilhetesPorOrigem(lerCidade("origem")));
                    case 3 -> System.out.print(relatorios.relatorioArrecadacao());
                    case 4 -> System.out.print(relatorios.relatorioClientesComMaiorGasto());
                    case 5 -> System.out.print(relatorios.relatorioTotalPorOrigem(lerCidade("origem")));
                    case 6 -> {
                        Cidade destino = lerCidade("destino");
                        LocalDate data = lerData("Data de chegada (AAAA-MM-DD): ");
                        System.out.print(relatorios.relatorioBilhetesChegando(destino, data));
                    }
                    case 7 -> {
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

    private int lerInteiro(String mensagem) {
        System.out.print(mensagem);
        return Integer.parseInt(leitor.nextLine().trim());
    }

    private Cidade lerCidade(String papel) {
        List<Cidade> cidades = Rota.cidadesAtendidas();
        System.out.println("Cidades atendidas:");
        for (int i = 0; i < cidades.size(); i++) {
            System.out.println((i + 1) + ". " + cidades.get(i).getNome());
        }
        int opcao = lerInteiro("Escolha a cidade de " + papel + ": ");
        if (opcao < 1 || opcao > cidades.size()) {
            throw new IllegalArgumentException(
                    "Opção inválida. Escolha um número entre 1 e " + cidades.size() + ".");
        }
        return cidades.get(opcao - 1);
    }

    private LocalDate lerData(String mensagem) {
        System.out.print(mensagem);
        String informada = leitor.nextLine().trim();
        if (!informada.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("Data inválida. Informe a data no formato AAAA-MM-DD.");
        }
        try {
            return LocalDate.parse(informada);
        } catch (DateTimeException e) {
            throw new IllegalArgumentException("Data inválida. Informe uma data existente no formato AAAA-MM-DD.");
        }
    }

    public void executar() {
        int opcao = -1;
        while (opcao != 0) {
            try {
                opcao = mostrarMenu();
                switch (opcao) {
                    case 1 -> cadastrarCliente();
                    case 2 -> gerarRotas();
                    case 3 -> cadastrarVoos();
                    case 4 -> gerarVoosAutomaticamente();
                    case 5 -> procurarVoos();
                    case 6 -> criarBilhete();
                    case 7 -> comprarBilhete();
                    case 8 -> gerarBilhetesAleatorios();
                    case 9 -> menuRelatorios();
                    case 0 -> System.out.println("Encerrando o sistema. Até logo!");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (NoSuchElementException e) {
                System.out.println("\nEntrada encerrada. Finalizando o sistema.");
                opcao = 0;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número válido.");
                opcao = -1;
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
                opcao = -1;
            } catch (IllegalStateException e) {
                System.out.println("Não foi possível concluir: " + e.getMessage()
                        + " Gere ou cadastre mais voos e tente novamente.");
                opcao = -1;
            }
        }
    }

    public static void main(String[] args) {
        new App(new Scanner(System.in)).executar();
    }
}
