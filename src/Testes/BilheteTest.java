import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class BilheteTest {

    private static final LocalDate VIAGEM = LocalDate.of(2027, 3, 1);

    private Cliente cliente;
    private Voo bhFor;
    private Voo forNat;
    private Voo natRec;

    @BeforeEach
    void preparar() {
        cliente = new Cliente("Lito", "Souza");
        bhFor = new Voo(new Rota(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA), VIAGEM, 500.0);
        forNat = new Voo(new Rota(Cidade.FORTALEZA, Cidade.NATAL), VIAGEM, 300.0);
        natRec = new Voo(new Rota(Cidade.NATAL, Cidade.RECIFE), VIAGEM, 200.0);
    }

    private Bilhete regular(int diasAntecedencia) {
        Bilhete bilhete = new BilheteRegular(cliente, VIAGEM.minusDays(diasAntecedencia));
        bilhete.adicionarVoo(bhFor);
        return bilhete;
    }

    @Test
    void semAjusteEntre7e89Dias() {
        assertEquals(500.0, regular(30).calcularPrecoVenda(), 0.001);
        assertEquals(500.0, regular(7).calcularPrecoVenda(), 0.001);
        assertEquals(500.0, regular(89).calcularPrecoVenda(), 0.001);
    }

    @Test
    void descontoDe5PorCentoCom90Dias() {
        assertEquals(475.0, regular(90).calcularPrecoVenda(), 0.001);
        assertEquals(475.0, regular(119).calcularPrecoVenda(), 0.001);
    }

    @Test
    void descontoDe8PorCentoCom120Dias() {
        assertEquals(460.0, regular(120).calcularPrecoVenda(), 0.001);
        assertEquals(460.0, regular(200).calcularPrecoVenda(), 0.001);
    }

    @Test
    void acrescimoDe10PorCentoComMenosDe7Dias() {
        assertEquals(550.0, regular(6).calcularPrecoVenda(), 0.001);
        assertEquals(550.0, regular(0).calcularPrecoVenda(), 0.001);
    }

    @Test
    void prazoConsideraDataDoPrimeiroVoo() {
        Bilhete bilhete = regular(120);
        assertTrue(bilhete.adicionarVoo(forNat));
        assertEquals(800.0 * 0.92, bilhete.calcularPrecoVenda(), 0.001);
    }

    @Test
    void bilheteVazioNaoTemAjuste() {
        assertEquals(0.0, new BilheteRegular(cliente).calcularPrecoVenda(), 0.001);
    }

    @Test
    void promoDa20PorCentoSobreOPrecoAnterior() {
        BilhetePromo promo = new BilhetePromo(cliente, VIAGEM.minusDays(30));
        promo.adicionarVoo(bhFor);
        assertEquals(400.0, promo.calcularPrecoVenda(), 0.001);
    }

    @Test
    void promoAcumulaComPrazo() {
        BilhetePromo promo = new BilhetePromo(cliente, VIAGEM.minusDays(120));
        promo.adicionarVoo(bhFor);
        assertEquals(500.0 * 0.92 * 0.8, promo.calcularPrecoVenda(), 0.001);

        BilhetePromo urgente = new BilhetePromo(cliente, VIAGEM.minusDays(3));
        urgente.adicionarVoo(bhFor);
        assertEquals(500.0 * 1.10 * 0.8, urgente.calcularPrecoVenda(), 0.001);
    }

    @Test
    void promoAceitaNoMaximoDoisVoos() {
        BilhetePromo promo = new BilhetePromo(cliente, VIAGEM.minusDays(30));
        assertTrue(promo.adicionarVoo(bhFor));
        assertTrue(promo.adicionarVoo(forNat));
        assertFalse(promo.adicionarVoo(natRec));
        assertEquals(2, promo.getVoos().size());
    }

    @Test
    void regularAceitaMaisDeDoisVoos() {
        Bilhete bilhete = regular(30);
        assertTrue(bilhete.adicionarVoo(forNat));
        assertTrue(bilhete.adicionarVoo(natRec));
        assertEquals(3, bilhete.getVoos().size());
    }
}
