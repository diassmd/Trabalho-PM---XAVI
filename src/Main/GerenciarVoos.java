import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class GerenciarVoos {
    private static final int DIAS_PERIODO = 50;
    private static final int PROBABILIDADE_VOO_PERCENTUAL = 80;

    private final Random random;

    public GerenciarVoos() {
        this(new Random());
    }

    GerenciarVoos(Random random) {
        this.random = random;
    }

    public List<Optional<Rota>> gerenciadorVoos() {
        List<Optional<Rota>> rotasPorDia = new ArrayList<>(DIAS_PERIODO);
        Cidade[] cidades = Cidade.values();

        for (int dia = 0; dia < DIAS_PERIODO; dia++) {
            if (random.nextInt(100) >= PROBABILIDADE_VOO_PERCENTUAL) {
                rotasPorDia.add(Optional.empty());
                continue;
            }

            Cidade primeiraCidade = cidades[random.nextInt(cidades.length)];
            Cidade segundaCidade = cidades[random.nextInt(cidades.length)];
            while (segundaCidade == primeiraCidade) {
                segundaCidade = cidades[random.nextInt(cidades.length)];
            }

            rotasPorDia.add(Optional.of(Rota.criarRota(primeiraCidade, segundaCidade)));
        }

        return rotasPorDia;
    }
}
