import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class GeradorBilhetesTest {

    private static List<Voo> gerarVoos(Random sorteio) {
        List<Rota> rotas = new ArrayList<>();
        for (Cidade origem : Cidade.values()) {
            for (Cidade destino : Cidade.values()) {
                if (origem != destino) {
                    rotas.add(new Rota(origem, destino));
                }
            }
        }
        return new GeradorVoos(sorteio).gerarVoos(rotas, LocalDate.now().plusDays(10));
    }

    @Test
    void gera1000BilhetesComADistribuicaoPedida() {
        List<Voo> voos = gerarVoos(new Random(42));
        Voo lotado = new Voo(new Rota(Cidade.NATAL, Cidade.RECIFE), LocalDate.now().plusDays(5), 100);
        for (int i = 0; i < lotado.getCapacidade(); i++) {
            lotado.reservarVaga();
        }
        voos.add(lotado);
        List<Cliente> clientes = Arrays.asList(new Cliente("Ana", "Silva"), new Cliente("Joao", "Santos"));

        List<Bilhete> bilhetes = new GeradorBilhetes(new Random(123)).gerarBilhetes(clientes, voos);

        assertEquals(1000, bilhetes.size());
        int[] contagem = new int[4];
        Set<Cidade> origens = new HashSet<>();
        Set<Cliente> compradores = new HashSet<>();
        for (Bilhete bilhete : bilhetes) {
            List<Voo> trecho = bilhete.getVoos();
            assertTrue(trecho.size() >= 1 && trecho.size() <= 4);
            contagem[trecho.size() - 1]++;
            origens.add(bilhete.getOrigem());
            compradores.add(bilhete.getCliente());
            assertTrue(clientes.contains(bilhete.getCliente()));
            assertEquals(trecho.size(), new HashSet<>(trecho).size());
            for (int i = 0; i < trecho.size(); i++) {
                Voo atual = trecho.get(i);
                assertTrue(voos.contains(atual) && atual.temVagas());
                if (i > 0) {
                    Voo anterior = trecho.get(i - 1);
                    assertSame(anterior.getDestino(), atual.getOrigem());
                    assertTrue(atual.getData().equals(anterior.getData())
                            || atual.getData().equals(anterior.getData().plusDays(1)));
                }
            }
        }
        assertArrayEquals(new int[]{500, 300, 100, 100}, contagem);
        assertEquals(Cidade.values().length, origens.size());
        assertEquals(clientes.size(), compradores.size());
    }

    @Test
    void geracaoNaoVendeNemReservaVagas() {
        List<Voo> voos = gerarVoos(new Random(9));
        List<Cliente> clientes = Arrays.asList(new Cliente("Ana", "Silva"));
        new GeradorBilhetes(new Random(1)).gerarBilhetes(clientes, voos);

        assertTrue(clientes.get(0).getHistorico().isEmpty());
        for (Voo voo : voos) {
            assertEquals(0, voo.getPassageirosVendidos());
        }
    }

    @Test
    void rejeitaPercursosImpossiveis() {
        List<Voo> voos = gerarVoos(new Random(42));
        List<Cliente> clientes = Arrays.asList(new Cliente("Ana", "Silva"));
        assertThrows(IllegalStateException.class,
                () -> new GeradorBilhetes().gerarBilhetes(clientes, Arrays.asList(voos.get(0))));
    }

    @Test
    void rejeitaClientesEVoosInvalidos() {
        List<Voo> voos = gerarVoos(new Random(42));
        assertThrows(IllegalArgumentException.class,
                () -> new GeradorBilhetes().gerarBilhetes(new ArrayList<Cliente>(), voos));
        assertThrows(IllegalArgumentException.class,
                () -> new GeradorBilhetes().gerarBilhetes(Arrays.asList(new Cliente("Ana", "Silva")), new ArrayList<Voo>()));
        assertThrows(IllegalArgumentException.class,
                () -> new GeradorBilhetes().gerarBilhetes(null, voos));
    }
}
