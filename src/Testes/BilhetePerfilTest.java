// Desenvolvido com apoio de Copilot SDK no VS Code (versão não informada).
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BilhetePerfilTest {

    @Test
    void clienteRegularRecebeDescontoNoQuintoBilhete() {
        Cliente cliente = new Cliente("Daniel", "Costa");
        for (int i = 0; i < 4; i++) {
            cliente.adicionarBilhete(new BilheteRegular(cliente));
        }

        assertEquals(0.13, new ClienteRegular().calcularDesconto(cliente, LocalDate.of(2026, 12, 4)), 0.001);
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

    private Voo criarVoo(double precoBase) {
        Rota rota = new Rota(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA);
        return new Voo(rota, LocalDate.of(2026, 12, 10), precoBase);
    }
}
