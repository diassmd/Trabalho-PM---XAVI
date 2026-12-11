import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class GeradorVoosTest {

    private static List<Rota> todasAsRotas() {
        List<Rota> rotas = new ArrayList<>();
        for (Cidade origem : Cidade.values()) {
            for (Cidade destino : Cidade.values()) {
                if (origem != destino) {
                    rotas.add(new Rota(origem, destino));
                }
            }
        }
        return rotas;
    }

    @Test
    void usa25Rotas50DiasE80PorCentoDeChance() {
        LocalDate inicio = LocalDate.of(2027, 1, 1);
        List<Voo> voos = new GeradorVoos(new Random(7)).gerarVoos(todasAsRotas(), inicio);

        Set<Rota> rotasUsadas = new HashSet<>();
        for (Voo voo : voos) {
            rotasUsadas.add(voo.getRota());
            assertFalse(voo.getData().isBefore(inicio));
            assertTrue(voo.getData().isBefore(inicio.plusDays(50)));
        }
        assertEquals(25, rotasUsadas.size());

        double proporcao = voos.size() / (25.0 * 50.0);
        assertEquals(0.80, proporcao, 0.05);
    }

    @Test
    void naoGeraDoisVoosParaMesmaRotaNoMesmoDia() {
        List<Voo> voos = new GeradorVoos(new Random(3)).gerarVoos(todasAsRotas(), LocalDate.of(2027, 1, 1));
        assertEquals(voos.size(), new HashSet<>(voos).size());
    }

    @Test
    void precosSaoPositivos() {
        for (Voo voo : new GeradorVoos(new Random(5)).gerarVoos(todasAsRotas(), LocalDate.of(2027, 1, 1))) {
            assertTrue(voo.getPrecoBase() > 0);
            assertEquals(150, voo.vagasRestantes());
        }
    }

    @Test
    void comMenosDe25RotasUsaTodasAsDisponiveis() {
        List<Rota> poucas = todasAsRotas().subList(0, 4);
        Set<Rota> usadas = new HashSet<>();
        for (Voo voo : new GeradorVoos(new Random(1)).gerarVoos(poucas, LocalDate.of(2027, 1, 1))) {
            usadas.add(voo.getRota());
        }
        assertEquals(4, usadas.size());
    }

    @Test
    void periodoPersonalizadoEAceito() {
        LocalDate inicio = LocalDate.of(2027, 1, 1);
        for (Voo voo : new GeradorVoos(new Random(2)).gerarVoos(todasAsRotas(), inicio, 365)) {
            assertTrue(voo.getData().isBefore(inicio.plusDays(365)));
        }
    }

    @Test
    void rejeitaParametrosInvalidos() {
        GeradorVoos gerador = new GeradorVoos();
        LocalDate inicio = LocalDate.of(2027, 1, 1);
        assertThrows(IllegalArgumentException.class, () -> gerador.gerarVoos(null, inicio));
        assertThrows(IllegalArgumentException.class, () -> gerador.gerarVoos(new ArrayList<>(), inicio));
        assertThrows(IllegalArgumentException.class, () -> gerador.gerarVoos(todasAsRotas(), null));
        assertThrows(IllegalArgumentException.class, () -> gerador.gerarVoos(todasAsRotas(), inicio, 0));
    }
}
