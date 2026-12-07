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
            cliente.adicionarBilhete(new Bilhete(cliente));
        }

        assertEquals(0.13, new ClienteRegular().calcularDesconto(cliente, LocalDate.of(2026, 12, 4)), 0.001);
    }

    @Test
    void deveManterPrecoComDescontoDepoisDaVenda() {
        Cliente cliente = new Cliente("Ana", "Silva");
        Voo voo = criarVoo(500.0);
        Agencia agencia = new Agencia();
        Bilhete bilhete = agencia.gerarBilhete(cliente, Collections.singletonList(voo));

        bilhete.registrarPrecoVenda(new Funcionario(), LocalDate.of(2026, 12, 4));

        assertTrue(agencia.venderBilhete(bilhete));
        assertEquals(50.0, bilhete.calcularPrecoVenda(), 0.001);
        assertEquals(50.0, cliente.calcularTotalGasto(), 0.001);
        assertEquals(1, cliente.getHistorico().size());
    }

    @Test
    void deveSomarPrecosFinaisDeTodosOsBilhetesComprados() {
        Cliente cliente = new Cliente("Eva", "Mendes");
        Agencia agencia = new Agencia();
        Bilhete bilheteComDesconto = agencia.gerarBilhete(
                cliente, Collections.singletonList(criarVoo(500.0)));
        Bilhete bilheteSemDesconto = agencia.gerarBilhete(
                cliente, Collections.singletonList(criarVoo(300.0)));

        bilheteComDesconto.registrarPrecoVenda(new Funcionario(), LocalDate.of(2026, 12, 4));
        bilheteSemDesconto.registrarPrecoVenda(
                (clienteDaVenda, dataCompra) -> 0.0, LocalDate.of(2026, 12, 4));

        assertTrue(agencia.venderBilhete(bilheteComDesconto));
        assertTrue(agencia.venderBilhete(bilheteSemDesconto));

        assertEquals(50.0, bilheteComDesconto.calcularPrecoVenda(), 0.001);
        assertEquals(300.0, bilheteSemDesconto.calcularPrecoVenda(), 0.001);
        assertEquals(350.0, cliente.calcularTotalGasto(), 0.001);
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

    @Test
    void naoDevePermitirRegistrarPrecoDoBilheteMaisDeUmaVez() {
        Bilhete bilhete = new Bilhete(new Cliente("Carla", "Lima"));
        bilhete.adicionarVoo(criarVoo(500.0));
        IPerfil perfil = (cliente, dataCompra) -> 0.13;

        bilhete.registrarPrecoVenda(perfil, LocalDate.of(2026, 12, 4));

        assertThrows(IllegalStateException.class,
                () -> bilhete.registrarPrecoVenda(perfil, LocalDate.of(2026, 12, 4)));
        assertEquals(435.0, bilhete.calcularPrecoVenda(), 0.001);
    }

    private Voo criarVoo(double precoBase) {
        Rota rota = new Rota(Cidade.BELO_HORIZONTE, Cidade.FORTALEZA);
        return new Voo(rota, LocalDate.of(2026, 12, 10), precoBase);
    }
}
