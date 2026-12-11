import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BilhetePerfilTest {

    private static final LocalDate COMPRA = LocalDate.of(2026, 12, 1);
    private static final LocalDate VIAGEM = COMPRA.plusDays(30);

    private Voo criarVoo(double precoBase) {
        return new Voo(new Rota(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA), VIAGEM, precoBase);
    }

    private Bilhete comprar(Cliente cliente, LocalDate dataCompra, double preco) {
        Bilhete bilhete = new BilheteRegular(cliente, dataCompra);
        bilhete.adicionarVoo(new Voo(new Rota(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA), dataCompra.plusDays(30), preco));
        cliente.adicionarBilhete(bilhete);
        return bilhete;
    }

    @Test
    void clienteRegularRecebeDescontoNoQuintoBilhete() {
        Cliente cliente = new Cliente("Daniel", "Costa");
        for (int i = 0; i < 4; i++) {
            cliente.adicionarBilhete(new BilheteRegular(cliente));
        }

        assertEquals(0.13, new ClienteRegular().calcularDesconto(cliente, LocalDate.of(2026, 12, 4)), 0.001);
    }

    @Test
    void clienteRegularPagaPrecoCheioAteOQuartoBilheteEDescontoNoQuinto() {
        Cliente cliente = new Cliente("Daniel", "Costa");
        for (int i = 0; i < 4; i++) {
            assertEquals(100.0, comprar(cliente, COMPRA, 100.0).calcularPrecoVenda(), 0.001);
        }
        assertEquals(87.0, comprar(cliente, COMPRA, 100.0).calcularPrecoVenda(), 0.001);
        assertEquals(100.0, comprar(cliente, COMPRA, 100.0).calcularPrecoVenda(), 0.001);
    }

    @Test
    void descontoFixadoNaCompraNaMudaDepois() {
        Cliente cliente = new Cliente("Daniel", "Costa");
        Bilhete primeiro = comprar(cliente, COMPRA, 100.0);
        for (int i = 0; i < 3; i++) {
            comprar(cliente, COMPRA, 100.0);
        }
        comprar(cliente, COMPRA, 100.0);
        assertEquals(100.0, primeiro.calcularPrecoVenda(), 0.001);
        assertEquals(487.0, cliente.calcularTotalGasto(), 0.001);
    }

    @Test
    void funcionarioTem90PorCentoDeDescontoEmQualquerBilhete() {
        Cliente funcionario = new Cliente("Ana", "Lima", new Funcionario());
        for (int i = 0; i < 6; i++) {
            assertEquals(10.0, comprar(funcionario, COMPRA, 100.0).calcularPrecoVenda(), 0.001);
        }
        assertEquals(60.0, funcionario.calcularTotalGasto(), 0.001);
    }

    @Test
    void funcionarioAcumulaDescontoDoPromo() {
        Cliente funcionario = new Cliente("Ana", "Lima", new Funcionario());
        Bilhete promo = new BilhetePromo(funcionario, COMPRA);
        promo.adicionarVoo(criarVoo(1000.0));
        assertEquals(1000.0 * 0.8 * 0.1, promo.calcularPrecoVenda(), 0.001);
    }

    @Test
    void parenteTem75PorCentoEmAteDoisBilhetesPorAno() {
        Cliente parente = new Cliente("Beto", "Lima", new Parente());
        assertEquals(25.0, comprar(parente, COMPRA, 100.0).calcularPrecoVenda(), 0.001);
        assertEquals(25.0, comprar(parente, COMPRA, 100.0).calcularPrecoVenda(), 0.001);
        assertEquals(100.0, comprar(parente, COMPRA, 100.0).calcularPrecoVenda(), 0.001);
    }

    @Test
    void parenteRenovaOLimiteNoAnoSeguinte() {
        Cliente parente = new Cliente("Beto", "Lima", new Parente());
        comprar(parente, LocalDate.of(2026, 12, 31), 100.0);
        comprar(parente, LocalDate.of(2026, 12, 31), 100.0);
        assertEquals(0.0, parente.calcularDesconto(LocalDate.of(2026, 12, 31)), 0.001);
        assertEquals(0.75, parente.calcularDesconto(LocalDate.of(2027, 1, 1)), 0.001);
        assertEquals(25.0, comprar(parente, LocalDate.of(2027, 1, 1), 100.0).calcularPrecoVenda(), 0.001);
    }

    @Test
    void bilheteNaoVendidoMostraDescontoPrevistoDoPerfil() {
        Cliente funcionario = new Cliente("Ana", "Lima", new Funcionario());
        Bilhete bilhete = new BilheteRegular(funcionario, COMPRA);
        bilhete.adicionarVoo(criarVoo(200.0));
        assertEquals(0.90, bilhete.getDescontoPerfil(), 0.001);
        assertEquals(20.0, bilhete.calcularPrecoVenda(), 0.001);
    }

    @Test
    void perfisRejeitamParametrosNulos() {
        Cliente cliente = new Cliente("Ana", "Lima");
        assertThrows(IllegalArgumentException.class, () -> new Funcionario().calcularDesconto(null, COMPRA));
        assertThrows(IllegalArgumentException.class, () -> new Parente().calcularDesconto(cliente, null));
        assertThrows(IllegalArgumentException.class, () -> new ClienteRegular().calcularDesconto(cliente, null));
    }

    @Test
    void bilheteDeOutroClienteNaoEAceito() {
        Cliente a = new Cliente("Ana", "Lima");
        Cliente b = new Cliente("Bia", "Lima");
        assertThrows(IllegalArgumentException.class, () -> a.adicionarBilhete(new BilheteRegular(b)));
    }

    @Test
    void naoDeveRegistrarBilheteQuandoVooEstaLotado() {
        Cliente cliente = new Cliente("Bruno", "Souza");
        Voo voo = criarVoo(500.0);
        for (int i = 0; i < voo.getCapacidade(); i++) {
            voo.reservarVaga();
        }
        Agencia agencia = new Agencia();
        Bilhete bilhete = agencia.gerarBilhete(cliente, Collections.singletonList(voo));

        assertFalse(agencia.venderBilhete(bilhete));
        assertTrue(cliente.getHistorico().isEmpty());
        assertEquals(0.0, cliente.calcularTotalGasto(), 0.001);
    }
}
