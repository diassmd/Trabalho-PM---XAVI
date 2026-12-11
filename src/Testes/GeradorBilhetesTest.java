import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class GeradorBilhetesTest {
    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) throw new AssertionError(mensagem);
    }

    public static void main(String[] args) {
        LocalDate data = LocalDate.now().plusDays(10);
        List<Voo> voos = new ArrayList<>();
        Random sorteio = new Random(42);
        List<Rota> rotas = new ArrayList<>();
        for (Cidade origem : Cidade.values()) {
            for (Cidade destino : Cidade.values()) {
                if (origem != destino) rotas.add(new Rota(origem, destino));
            }
        }
        // Massa de teste: 25 rotas, 50 dias, 80% de chance.
        java.util.Collections.shuffle(rotas, sorteio);
        for (int dia = 0; dia < 50; dia++) {
            for (Rota rota : rotas.subList(0, 25)) {
                if (sorteio.nextDouble() < 0.8) {
                    voos.add(new Voo(rota, data.plusDays(dia), 100));
                }
            }
        }
        Voo lotado = new Voo(new Rota(Cidade.NATAL, Cidade.RECIFE), data, 100);
        for (int i = 0; i < lotado.getCapacidade(); i++) lotado.reservarVaga();
        voos.add(lotado);
        List<Cliente> clientes = Arrays.asList(new Cliente("Ana", "Silva"),
                new Cliente("Joao", "Santos"));
        List<Bilhete> bilhetes = new GeradorBilhetes(new Random(123))
                .gerarBilhetes(clientes, voos);
        verificar(bilhetes.size() == 1000, "Total incorreto");
        int[] contagem = new int[4];
        Set<Cidade> origens = new HashSet<>();
        Set<Cliente> compradores = new HashSet<>();
        for (Bilhete bilhete : bilhetes) {
            List<Voo> trecho = bilhete.getVoos();
            verificar(trecho.size() >= 1 && trecho.size() <= 4, "Tamanho invalido");
            contagem[trecho.size() - 1]++;
            origens.add(bilhete.getOrigem());
            compradores.add(bilhete.getCliente());
            verificar(clientes.contains(bilhete.getCliente()), "Cliente invalido");
            verificar(new HashSet<>(trecho).size() == trecho.size(), "Voo repetido");
            for (int i = 0; i < trecho.size(); i++) {
                Voo atual = trecho.get(i);
                verificar(voos.contains(atual) && atual.temVagas(), "Voo indisponivel");
                if (i > 0) {
                    Voo anterior = trecho.get(i - 1);
                    verificar(anterior.getDestino() == atual.getOrigem(), "Conexao invalida");
                    verificar(atual.getData().equals(anterior.getData()) ||
                            atual.getData().equals(anterior.getData().plusDays(1)), "Data invalida");
                }
            }
        }
        verificar(Arrays.equals(contagem, new int[]{500, 300, 100, 100}), "Distribuicao incorreta");
        verificar(origens.size() == Cidade.values().length, "Origens sem variedade");
        verificar(compradores.size() == clientes.size(), "Clientes sem variedade");
        for (Cliente cliente : clientes) verificar(cliente.getHistorico().isEmpty(), "Venda indevida");
        for (Voo voo : voos) if (voo != lotado) verificar(voo.getPassageirosVendidos() == 0, "Reserva indevida");
        try {
            new GeradorBilhetes().gerarBilhetes(clientes, Arrays.asList(voos.get(0)));
            throw new AssertionError("Deveria rejeitar percursos impossiveis");
        } catch (IllegalStateException esperado) { }
        try {
            new GeradorBilhetes().gerarBilhetes(new ArrayList<Cliente>(), voos);
            throw new AssertionError("Deveria rejeitar clientes vazios");
        } catch (IllegalArgumentException esperado) { }
        System.out.println("Testes aprovados: " + bilhetes.size() + " bilhetes, distribuicao "
                + Arrays.toString(contagem) + ", " + origens.size() + " origens.");
    }
}
