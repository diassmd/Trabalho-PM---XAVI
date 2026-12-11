import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class RelatoriosTest {

    private static final LocalDate VIAGEM = LocalDate.of(2027, 3, 10);
    private static final LocalDate COMPRA = VIAGEM.minusDays(30);

    private List<Cliente> clientes;
    private Relatorios relatorios;

    @BeforeEach
    void preparar() {
        clientes = new ArrayList<>();
        relatorios = new Relatorios(clientes);
    }

    private Cliente cliente(String nome) {
        Cliente cliente = new Cliente(nome, "Teste");
        clientes.add(cliente);
        return cliente;
    }

    private Voo voo(Cidade origem, Cidade destino, LocalDate data, double preco) {
        return new Voo(new Rota(origem, destino), data, preco);
    }

    private Bilhete vender(Cliente cliente, LocalDate dataCompra, Voo... voos) {
        Bilhete bilhete = new BilheteRegular(cliente, dataCompra);
        for (Voo voo : voos) {
            assertTrue(bilhete.adicionarVoo(voo));
        }
        cliente.adicionarBilhete(bilhete);
        return bilhete;
    }

    @Test
    void top5TrazSomenteOsCincoMaioresEmOrdem() {
        double[] precos = {100, 700, 300, 600, 200, 500, 400};
        List<Cliente> todos = new ArrayList<>();
        for (int i = 0; i < precos.length; i++) {
            Cliente c = cliente("C" + i);
            todos.add(c);
            vender(c, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.RECIFE, VIAGEM, precos[i]));
        }

        List<Cliente> top = relatorios.clientesComMaiorGasto();

        assertEquals(5, top.size());
        assertEquals(List.of(todos.get(1), todos.get(3), todos.get(5), todos.get(6), todos.get(2)), top);
    }

    @Test
    void top5SomaTodosOsBilhetesDoCliente() {
        Cliente muitos = cliente("Muitos");
        Cliente caro = cliente("Caro");
        vender(muitos, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.NATAL, VIAGEM, 200));
        vender(muitos, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.NATAL, VIAGEM, 200));
        vender(muitos, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.NATAL, VIAGEM, 200));
        vender(caro, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.NATAL, VIAGEM, 500));

        assertEquals(muitos, relatorios.clientesComMaiorGasto().get(0));
    }

    @Test
    void top5IgnoraClientesSemCompra() {
        cliente("SemCompra");
        Cliente comprou = cliente("Comprou");
        vender(comprou, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.NATAL, VIAGEM, 300));

        assertEquals(List.of(comprou), relatorios.clientesComMaiorGasto());
    }

    @Test
    void top5SemVendasInformaQueNaoHaBilhetes() {
        cliente("SemCompra");
        assertTrue(relatorios.clientesComMaiorGasto().isEmpty());
        assertTrue(relatorios.relatorioClientesComMaiorGasto().contains("Nenhum bilhete vendido"));
    }

    @Test
    void top5ComEmpateDesempataPeloMenorRegistro() {
        Cliente primeiro = cliente("Primeiro");
        Cliente segundo = cliente("Segundo");
        vender(segundo, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.NATAL, VIAGEM, 300));
        vender(primeiro, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.NATAL, VIAGEM, 300));

        assertEquals(List.of(primeiro, segundo), relatorios.clientesComMaiorGasto());
    }

    @Test
    void totalPorOrigemSomaSoBilhetesQueSaemDaCidade() {
        Cliente a = cliente("A");
        Cliente b = cliente("B");
        vender(a, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA, VIAGEM, 500));
        vender(b, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.RECIFE, VIAGEM, 300));
        vender(b, COMPRA, voo(Cidade.NATAL, Cidade.BELO_HORIZONTE, VIAGEM, 900));

        assertEquals(800.0, relatorios.totalVendidoPorOrigem(Cidade.BELO_HORIZONTE), 0.001);
        assertEquals(900.0, relatorios.totalVendidoPorOrigem(Cidade.NATAL), 0.001);
        assertEquals(0.0, relatorios.totalVendidoPorOrigem(Cidade.SAO_LUIS), 0.001);
    }

    @Test
    void origemDoBilheteComConexaoEAPrimeiraCidade() {
        Cliente a = cliente("A");
        vender(a, COMPRA,
                voo(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA, VIAGEM, 500),
                voo(Cidade.FORTALEZA, Cidade.NATAL, VIAGEM, 300));

        assertEquals(420.0, relatorios.totalVendidoPorOrigem(Cidade.BELO_HORIZONTE), 0.001);
        assertEquals(0.0, relatorios.totalVendidoPorOrigem(Cidade.FORTALEZA), 0.001);
    }

    @Test
    void bilheteNaoVendidoNaoEntraNoTotal() {
        Cliente a = cliente("A");
        Bilhete naoVendido = new BilheteRegular(a, COMPRA);
        naoVendido.adicionarVoo(voo(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA, VIAGEM, 500));

        assertEquals(0.0, relatorios.totalVendidoPorOrigem(Cidade.BELO_HORIZONTE), 0.001);
    }

    @Test
    void relatorioDeOrigemMostraQuantidadeETotal() {
        Cliente a = cliente("A");
        vender(a, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA, VIAGEM, 1500));

        String texto = relatorios.relatorioTotalPorOrigem(Cidade.BELO_HORIZONTE);

        assertTrue(texto.contains("Belo Horizonte"));
        assertTrue(texto.contains("Bilhetes vendidos: 1"));
        assertTrue(texto.contains("1.500,00"));
    }

    @Test
    void chegandoUsaDestinoFinalEDataDoUltimoVoo() {
        Cliente a = cliente("A");
        LocalDate dia2 = VIAGEM.plusDays(1);
        Bilhete comConexao = vender(a, COMPRA,
                voo(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA, VIAGEM, 500),
                voo(Cidade.FORTALEZA, Cidade.NATAL, dia2, 300));

        assertEquals(List.of(comConexao), relatorios.bilhetesChegandoEm(Cidade.NATAL, dia2));
        assertTrue(relatorios.bilhetesChegandoEm(Cidade.NATAL, VIAGEM).isEmpty());
        assertTrue(relatorios.bilhetesChegandoEm(Cidade.FORTALEZA, VIAGEM).isEmpty());
    }

    @Test
    void chegandoTrazBilhetesDeClientesDiferentes() {
        Cliente a = cliente("A");
        Cliente b = cliente("B");
        Bilhete b1 = vender(a, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.RECIFE, VIAGEM, 500));
        Bilhete b2 = vender(b, COMPRA, voo(Cidade.NATAL, Cidade.RECIFE, VIAGEM, 300));
        vender(b, COMPRA, voo(Cidade.NATAL, Cidade.RECIFE, VIAGEM.plusDays(5), 300));

        assertEquals(List.of(b1, b2), relatorios.bilhetesChegandoEm(Cidade.RECIFE, VIAGEM));
    }

    @Test
    void relatorioDeChegadasSemResultadoAvisa() {
        assertTrue(relatorios.relatorioBilhetesChegando(Cidade.NATAL, VIAGEM).contains("Nenhum bilhete"));
    }

    @Test
    void relatorioDeChegadasMostraClienteEItinerario() {
        Cliente a = cliente("Ana");
        vender(a, COMPRA,
                voo(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA, VIAGEM, 500),
                voo(Cidade.FORTALEZA, Cidade.NATAL, VIAGEM, 300));

        String texto = relatorios.relatorioBilhetesChegando(Cidade.NATAL, VIAGEM);

        assertTrue(texto.contains("Ana Teste"));
        assertTrue(texto.contains("Belo Horizonte -> Fortaleza -> Natal"));
        assertTrue(texto.contains("Total de bilhetes: 1"));
    }

    @Test
    void maiorVendaEntreDuasDatasUsaADataDaCompra() {
        LocalDate dia1 = LocalDate.of(2027, 1, 10);
        LocalDate dia2 = LocalDate.of(2027, 1, 11);
        Cliente a = cliente("A");
        Cliente b = cliente("B");
        vender(a, dia1, voo(Cidade.BELO_HORIZONTE, Cidade.RECIFE, VIAGEM, 400));
        vender(b, dia2, voo(Cidade.BELO_HORIZONTE, Cidade.RECIFE, VIAGEM, 300));
        vender(a, dia2, voo(Cidade.BELO_HORIZONTE, Cidade.RECIFE, VIAGEM, 300));

        assertEquals(400.0, relatorios.totalVendidoEm(dia1), 0.001);
        assertEquals(600.0, relatorios.totalVendidoEm(dia2), 0.001);
        assertEquals(Optional.of(dia2), relatorios.dataComMaiorVenda(dia1, dia2));
        assertEquals(Optional.of(dia2), relatorios.dataComMaiorVenda(dia2, dia1));
    }

    @Test
    void maiorVendaComValoresIguaisEEmpate() {
        LocalDate dia1 = LocalDate.of(2027, 1, 10);
        LocalDate dia2 = LocalDate.of(2027, 1, 11);
        Cliente a = cliente("A");
        vender(a, dia1, voo(Cidade.BELO_HORIZONTE, Cidade.RECIFE, VIAGEM, 400));
        vender(a, dia2, voo(Cidade.BELO_HORIZONTE, Cidade.RECIFE, VIAGEM, 400));

        assertTrue(relatorios.dataComMaiorVenda(dia1, dia2).isEmpty());
        assertTrue(relatorios.relatorioMaiorVenda(dia1, dia2).contains("Empate"));
    }

    @Test
    void relatorioDeMaiorVendaMostraAsDuasDatasEOVencedor() {
        LocalDate dia1 = LocalDate.of(2027, 1, 10);
        LocalDate dia2 = LocalDate.of(2027, 1, 11);
        Cliente a = cliente("A");
        vender(a, dia1, voo(Cidade.BELO_HORIZONTE, Cidade.RECIFE, VIAGEM, 400));

        String texto = relatorios.relatorioMaiorVenda(dia1, dia2);

        assertTrue(texto.contains("2027-01-10: R$ 400,00"));
        assertTrue(texto.contains("2027-01-11: R$ 0,00"));
        assertTrue(texto.contains("Maior venda: 2027-01-10"));
    }

    @Test
    void clienteCadastradoDepoisAparecePorqueAListaEECompartilhada() {
        Relatorios r = new Relatorios(clientes);
        Cliente tardio = cliente("Tardio");
        vender(tardio, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.RECIFE, VIAGEM, 250));

        assertEquals(250.0, r.totalVendidoPorOrigem(Cidade.BELO_HORIZONTE), 0.001);
    }

    @Test
    void parametrosNulosSaoRejeitados() {
        assertThrows(IllegalArgumentException.class, () -> new Relatorios(null));
        assertThrows(IllegalArgumentException.class, () -> relatorios.totalVendidoPorOrigem(null));
        assertThrows(IllegalArgumentException.class, () -> relatorios.bilhetesChegandoEm(null, VIAGEM));
        assertThrows(IllegalArgumentException.class, () -> relatorios.bilhetesChegandoEm(Cidade.NATAL, null));
        assertThrows(IllegalArgumentException.class, () -> relatorios.totalVendidoEm(null));
    }


    @Test
    void relatorioDoClienteMostraBilhetesETotalGasto() {
        Cliente ana = cliente("Ana");
        vender(ana, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA, VIAGEM, 500));
        vender(ana, COMPRA,
                voo(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA, VIAGEM, 500),
                voo(Cidade.FORTALEZA, Cidade.NATAL, VIAGEM, 300));

        String texto = relatorios.relatorioCliente(ana);

        assertTrue(texto.contains("Ana Teste"));
        assertTrue(texto.contains("Belo Horizonte -> Fortaleza | BilheteRegular"));
        assertTrue(texto.contains("Belo Horizonte -> Fortaleza -> Natal"));
        assertTrue(texto.contains("Total gasto: R$ 920,00"));
    }

    @Test
    void relatorioDoClienteSemComprasAvisa() {
        Cliente ana = cliente("Ana");
        assertTrue(relatorios.relatorioCliente(ana).contains("Nenhum bilhete comprado"));
    }

    @Test
    void relatorioDeBilhetesPorOrigemListaSomenteAsVendasDaCidade() {
        Cliente a = cliente("A");
        vender(a, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA, VIAGEM, 500));
        vender(a, COMPRA, voo(Cidade.NATAL, Cidade.RECIFE, VIAGEM, 300));

        String texto = relatorios.relatorioBilhetesPorOrigem(Cidade.BELO_HORIZONTE);

        assertTrue(texto.contains("Belo Horizonte -> Fortaleza"));
        assertFalse(texto.contains("Natal"));
        assertTrue(texto.contains("Total de bilhetes: 1"));
        assertTrue(relatorios.relatorioBilhetesPorOrigem(Cidade.SAO_LUIS).contains("Nenhum bilhete vendido"));
    }

    @Test
    void arrecadacaoSomaTudoEComissaoE6PorCento() {
        Cliente a = cliente("A");
        Cliente b = cliente("B");
        vender(a, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA, VIAGEM, 500));
        vender(b, COMPRA, voo(Cidade.NATAL, Cidade.RECIFE, VIAGEM, 500));

        assertEquals(1000.0, relatorios.totalArrecadado(), 0.001);
        assertEquals(60.0, relatorios.comissaoAgencia(), 0.001);
        String texto = relatorios.relatorioArrecadacao();
        assertTrue(texto.contains("Total arrecadado: R$ 1.000,00"));
        assertTrue(texto.contains("Comissão (6%): R$ 60,00"));
    }

    @Test
    void arrecadacaoSemVendasEZero() {
        assertEquals(0.0, relatorios.totalArrecadado(), 0.001);
        assertEquals(0.0, relatorios.comissaoAgencia(), 0.001);
    }

    @Test
    void relatoriosUsamOPrecoComDescontoDePerfil() {
        Cliente funcionario = new Cliente("Func", "Teste", new Funcionario());
        clientes.add(funcionario);
        vender(funcionario, COMPRA, voo(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA, VIAGEM, 1000));

        assertEquals(100.0, relatorios.totalArrecadado(), 0.001);
        assertEquals(100.0, funcionario.calcularTotalGasto(), 0.001);
    }

    @Test
    void relatoriosNovosRejeitamNulos() {
        assertThrows(IllegalArgumentException.class, () -> relatorios.relatorioCliente(null));
        assertThrows(IllegalArgumentException.class, () -> relatorios.relatorioBilhetesPorOrigem(null));
    }
}
