import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class Relatorios {

    private static final int TAMANHO_RANKING = 5;
    private static final double COMISSAO = 0.06;

    private final List<Cliente> clientes;

    public Relatorios(List<Cliente> clientes) {
        if (clientes == null) {
            throw new IllegalArgumentException("A lista de clientes é obrigatória.");
        }
        this.clientes = clientes;
    }

    public String relatorioCliente(Cliente cliente) {
        exigir(cliente, "O cliente é obrigatório.");
        StringBuilder sb = new StringBuilder("=== Dados do cliente ===\n");
        sb.append("Nome: ").append(cliente.getNome()).append(" ").append(cliente.getSobrenome()).append("\n");
        sb.append("Registro: ").append(cliente.getNumeroRegistro()).append("\n");
        sb.append("Perfil: ").append(cliente.getNomePerfil()).append("\n");
        List<Bilhete> historico = cliente.getHistorico();
        if (historico.isEmpty()) {
            sb.append("Nenhum bilhete comprado.\n");
        } else {
            sb.append("Bilhetes comprados:\n");
            for (Bilhete bilhete : historico) {
                sb.append(String.format("- %s | %s | comprado em %s | %s%n",
                        bilhete.getItinerario(), bilhete.getClass().getSimpleName(),
                        bilhete.getDataCompra(), Moeda.formatar(bilhete.calcularPrecoVenda())));
            }
        }
        sb.append("Total gasto: ").append(Moeda.formatar(cliente.calcularTotalGasto())).append("\n");
        return sb.toString();
    }

    public String relatorioBilhetesPorOrigem(Cidade origem) {
        List<Bilhete> bilhetes = bilhetesComOrigem(origem);
        StringBuilder sb = new StringBuilder("=== Bilhetes vendidos com origem em " + origem.getNome() + " ===\n");
        if (bilhetes.isEmpty()) {
            return sb.append("Nenhum bilhete vendido a partir dessa cidade.\n").toString();
        }
        for (Bilhete bilhete : bilhetes) {
            Cliente cliente = bilhete.getCliente();
            sb.append(String.format("%s %s (registro %d) | %s | viagem em %s | %s%n",
                    cliente.getNome(), cliente.getSobrenome(), cliente.getNumeroRegistro(),
                    bilhete.getItinerario(), bilhete.getVoos().get(0).getData(),
                    Moeda.formatar(bilhete.calcularPrecoVenda())));
        }
        sb.append("Total de bilhetes: ").append(bilhetes.size()).append("\n");
        return sb.toString();
    }

    public double totalArrecadado() {
        double total = 0.0;
        for (Bilhete bilhete : bilhetesVendidos()) {
            total += bilhete.calcularPrecoVenda();
        }
        return total;
    }

    public double comissaoAgencia() {
        return totalArrecadado() * COMISSAO;
    }

    public String relatorioArrecadacao() {
        return "=== Arrecadação da agência ===\n"
                + "Bilhetes vendidos: " + bilhetesVendidos().size() + "\n"
                + "Total arrecadado: " + Moeda.formatar(totalArrecadado()) + "\n"
                + "Comissão (6%): " + Moeda.formatar(comissaoAgencia()) + "\n";
    }

    public List<Cliente> clientesComMaiorGasto() {
        List<Cliente> ranking = new ArrayList<>();
        for (Cliente cliente : clientes) {
            if (!cliente.getHistorico().isEmpty()) {
                ranking.add(cliente);
            }
        }
        ranking.sort(Comparator.comparingDouble(Cliente::calcularTotalGasto).reversed()
                .thenComparingInt(Cliente::getNumeroRegistro));
        return new ArrayList<>(ranking.subList(0, Math.min(TAMANHO_RANKING, ranking.size())));
    }

    public String relatorioClientesComMaiorGasto() {
        StringBuilder sb = new StringBuilder("=== Os 5 clientes com maior gasto ===\n");
        List<Cliente> ranking = clientesComMaiorGasto();
        if (ranking.isEmpty()) {
            return sb.append("Nenhum bilhete vendido até o momento.\n").toString();
        }
        int posicao = 1;
        for (Cliente cliente : ranking) {
            sb.append(String.format("%dº %s %s (registro %d) - %s em %d bilhete(s)%n",
                    posicao++, cliente.getNome(), cliente.getSobrenome(), cliente.getNumeroRegistro(),
                    Moeda.formatar(cliente.calcularTotalGasto()), cliente.getHistorico().size()));
        }
        return sb.toString();
    }

    public List<Bilhete> bilhetesComOrigem(Cidade origem) {
        exigir(origem, "A cidade de origem é obrigatória.");
        List<Bilhete> resultado = new ArrayList<>();
        for (Bilhete bilhete : bilhetesVendidos()) {
            if (bilhete.getOrigem() == origem) {
                resultado.add(bilhete);
            }
        }
        return resultado;
    }

    public double totalVendidoPorOrigem(Cidade origem) {
        double total = 0.0;
        for (Bilhete bilhete : bilhetesComOrigem(origem)) {
            total += bilhete.calcularPrecoVenda();
        }
        return total;
    }

    public String relatorioTotalPorOrigem(Cidade origem) {
        List<Bilhete> bilhetes = bilhetesComOrigem(origem);
        return "=== Total vendido com origem em " + origem.getNome() + " ===\n"
                + "Bilhetes vendidos: " + bilhetes.size() + "\n"
                + "Valor total: " + Moeda.formatar(totalVendidoPorOrigem(origem)) + "\n";
    }

    public List<Bilhete> bilhetesChegandoEm(Cidade destino, LocalDate data) {
        exigir(destino, "A cidade de destino é obrigatória.");
        exigir(data, "A data é obrigatória.");
        List<Bilhete> resultado = new ArrayList<>();
        for (Bilhete bilhete : bilhetesVendidos()) {
            if (bilhete.getDestino() == destino && data.equals(dataChegada(bilhete))) {
                resultado.add(bilhete);
            }
        }
        return resultado;
    }

    public String relatorioBilhetesChegando(Cidade destino, LocalDate data) {
        List<Bilhete> bilhetes = bilhetesChegandoEm(destino, data);
        StringBuilder sb = new StringBuilder("=== Bilhetes chegando em " + destino.getNome() + " em " + data + " ===\n");
        if (bilhetes.isEmpty()) {
            return sb.append("Nenhum bilhete chega a essa cidade nessa data.\n").toString();
        }
        for (Bilhete bilhete : bilhetes) {
            Cliente cliente = bilhete.getCliente();
            sb.append(String.format("%s %s (registro %d) | %s | %s%n",
                    cliente.getNome(), cliente.getSobrenome(), cliente.getNumeroRegistro(),
                    bilhete.getItinerario(), Moeda.formatar(bilhete.calcularPrecoVenda())));
        }
        sb.append("Total de bilhetes: ").append(bilhetes.size()).append("\n");
        return sb.toString();
    }

    public double totalVendidoEm(LocalDate data) {
        exigir(data, "A data é obrigatória.");
        double total = 0.0;
        for (Bilhete bilhete : bilhetesVendidos()) {
            if (data.equals(bilhete.getDataCompra())) {
                total += bilhete.calcularPrecoVenda();
            }
        }
        return total;
    }

    public Optional<LocalDate> dataComMaiorVenda(LocalDate data1, LocalDate data2) {
        double total1 = totalVendidoEm(data1);
        double total2 = totalVendidoEm(data2);
        if (Math.abs(total1 - total2) < 0.005) {
            return Optional.empty();
        }
        return Optional.of(total1 > total2 ? data1 : data2);
    }

    public String relatorioMaiorVenda(LocalDate data1, LocalDate data2) {
        StringBuilder sb = new StringBuilder("=== Maior valor vendido entre duas datas ===\n");
        sb.append(data1).append(": ").append(Moeda.formatar(totalVendidoEm(data1))).append("\n");
        sb.append(data2).append(": ").append(Moeda.formatar(totalVendidoEm(data2))).append("\n");
        Optional<LocalDate> maior = dataComMaiorVenda(data1, data2);
        if (maior.isPresent()) {
            sb.append("Maior venda: ").append(maior.get()).append("\n");
        } else {
            sb.append("Empate: as duas datas têm o mesmo valor vendido.\n");
        }
        return sb.toString();
    }

    public static LocalDate dataChegada(Bilhete bilhete) {
        List<Voo> voos = bilhete.getVoos();
        return voos.isEmpty() ? null : voos.get(voos.size() - 1).getData();
    }

    private List<Bilhete> bilhetesVendidos() {
        List<Bilhete> vendidos = new ArrayList<>();
        for (Cliente cliente : clientes) {
            for (Bilhete bilhete : cliente.getHistorico()) {
                if (!bilhete.getVoos().isEmpty()) {
                    vendidos.add(bilhete);
                }
            }
        }
        return vendidos;
    }

    private static void exigir(Object valor, String mensagem) {
        if (valor == null) {
            throw new IllegalArgumentException(mensagem);
        }
    }
}
