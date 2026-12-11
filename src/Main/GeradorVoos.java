import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class GeradorVoos {

    public static final int NUMERO_ROTAS = 25;
    public static final int DIAS_PERIODO = 50;
    public static final double CHANCE_VOO = 0.80;

    private static final double PRECO_MINIMO = 200.0;
    private static final double PRECO_MAXIMO = 1500.0;

    private final Random random;

    public GeradorVoos() {
        this(new Random());
    }

    public GeradorVoos(Random random) {
        this.random = Objects.requireNonNull(random);
    }

    public List<Voo> gerarVoos(List<Rota> rotasDisponiveis, LocalDate inicio) {
        return gerarVoos(rotasDisponiveis, inicio, DIAS_PERIODO);
    }

    public List<Voo> gerarVoos(List<Rota> rotasDisponiveis, LocalDate inicio, int dias) {
        if (rotasDisponiveis == null || rotasDisponiveis.isEmpty()
                || rotasDisponiveis.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Informe rotas válidas.");
        }
        if (inicio == null) {
            throw new IllegalArgumentException("A data inicial é obrigatória.");
        }
        if (dias <= 0) {
            throw new IllegalArgumentException("O período deve ter ao menos um dia.");
        }

        List<Rota> rotas = new ArrayList<>(rotasDisponiveis);
        Collections.shuffle(rotas, random);
        rotas = rotas.subList(0, Math.min(NUMERO_ROTAS, rotas.size()));

        List<Voo> voos = new ArrayList<>();

        for (int dia = 0; dia < dias; dia++) {
            LocalDate data = inicio.plusDays(dia);
            for (Rota rota : rotas) {
                if (random.nextDouble() < CHANCE_VOO) {
                    voos.add(new Voo(rota, data, sortearPreco()));
                }
            }
        }

        return voos;
    }

    private double sortearPreco() {
        double preco = PRECO_MINIMO + random.nextDouble() * (PRECO_MAXIMO - PRECO_MINIMO);
        return Math.round(preco * 100.0) / 100.0;
    }
}
