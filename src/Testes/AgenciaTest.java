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
        assertEquals(800.0 * 0.92, bilhete.calcularPrecoVenda(), 0.001);
    }

    @Test
    void gerarBilhetePromoAplicaDescontoDePrazoEPromo() {
        Bilhete bilhete = agencia.gerarBilhete(cliente, doisVoos, true);
        assertTrue(bilhete instanceof BilhetePromo);
        assertEquals(800.0 * 0.92 * 0.8, bilhete.calcularPrecoVenda(), 0.001);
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
    void vendaRegistraPrecoComPrazoNoHistorico() {
        Bilhete bilhete = agencia.gerarBilhete(cliente, doisVoos, true);
        assertTrue(agencia.venderBilhete(bilhete));
        assertEquals(800.0 * 0.92 * 0.8, cliente.calcularTotalGasto(), 0.001);
    }
}
