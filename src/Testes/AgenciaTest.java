import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AgenciaTest {

    private Agencia agencia;
    private Cliente cliente;
    private List<Voo> doisVoos;
    private List<Voo> tresVoos;

    @BeforeEach
    void preparar() {
        agencia = new Agencia();
        cliente = new Cliente("Lito", "Souza");
        LocalDate data = LocalDate.now().plusDays(150);
        Voo v1 = new Voo(new Rota(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA), data, 500.0);
        Voo v2 = new Voo(new Rota(Cidade.FORTALEZA, Cidade.NATAL), data, 300.0);
        Voo v3 = new Voo(new Rota(Cidade.NATAL, Cidade.RECIFE), data, 200.0);
        doisVoos = Arrays.asList(v1, v2);
        tresVoos = Arrays.asList(v1, v2, v3);
    }

    @Test
    void gerarBilheteRegularAplicaDescontoDePrazo() {
        Bilhete bilhete = agencia.gerarBilhete(cliente, doisVoos);
        assertTrue(bilhete instanceof BilheteRegular);
        assertEquals(420.0 * 0.92, bilhete.calcularPrecoVenda(), 0.001);
    }

    @Test
    void gerarBilhetePromoAplicaDescontoDePrazoEPromo() {
        Bilhete bilhete = agencia.gerarBilhete(cliente, doisVoos, true);
        assertTrue(bilhete instanceof BilhetePromo);
        assertEquals(420.0 * 0.92 * 0.8, bilhete.calcularPrecoVenda(), 0.001);
    }

    @Test
    void bilhetePromoComTresVoosNaoEGerado() {
        assertNull(agencia.gerarBilhete(cliente, tresVoos, true));
    }

    @Test
    void bilheteRegularComTresVoosEGerado() {
        assertNotNull(agencia.gerarBilhete(cliente, tresVoos));
    }

    @Test
    void parametrosInvalidosNaoGeramBilhete() {
        assertNull(agencia.gerarBilhete(null, doisVoos));
        assertNull(agencia.gerarBilhete(cliente, null));
        assertNull(agencia.gerarBilhete(cliente, List.of()));
    }

    @Test
    void vendaRegistraPrecoComPrazoNoHistorico() {
        Bilhete bilhete = agencia.gerarBilhete(cliente, doisVoos, true);
        assertTrue(agencia.venderBilhete(bilhete));
        assertEquals(420.0 * 0.92 * 0.8, cliente.calcularTotalGasto(), 0.001);
    }

    @Test
    void vendaReservaUmaVagaEmCadaVoo() {
        Bilhete bilhete = agencia.gerarBilhete(cliente, doisVoos);
        assertTrue(agencia.venderBilhete(bilhete));
        for (Voo voo : doisVoos) {
            assertEquals(1, voo.getPassageirosVendidos());
        }
    }

    @Test
    void mesmoBilheteNaoPodeSerVendidoDuasVezes() {
        Bilhete bilhete = agencia.gerarBilhete(cliente, doisVoos);
        assertTrue(agencia.venderBilhete(bilhete));
        assertFalse(agencia.venderBilhete(bilhete));
        assertEquals(1, cliente.getHistorico().size());
        assertEquals(1, doisVoos.get(0).getPassageirosVendidos());
    }

    @Test
    void bilheteNuloOuVazioNaoEVendido() {
        assertFalse(agencia.venderBilhete(null));
        assertFalse(agencia.venderBilhete(new BilheteRegular(cliente)));
    }
}
