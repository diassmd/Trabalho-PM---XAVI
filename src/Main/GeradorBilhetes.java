import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Objects;

public class GeradorBilhetes {

    private final Random random;
    private final Agencia agencia = new Agencia();

    public GeradorBilhetes() {
        this(new Random());
    }

    public GeradorBilhetes(Random random) {
        this.random = Objects.requireNonNull(random);
    }

    public List<Bilhete> gerarBilhetes(
            List<Cliente> clientes, List<Voo> voos) {

        if (clientes == null || clientes.isEmpty()
                || clientes.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException(
                    "Informe clientes validos.");
        }

        if (voos == null || voos.isEmpty()
                || voos.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException(
                    "Informe voos validos.");
        }

        List<Voo> disponiveis = new ArrayList<>();

        for (Voo voo : voos) {
            if (voo.temVagas()) {
                disponiveis.add(voo);
            }
        }

        int[] quantidades = {500, 300, 100, 100};

        List<Bilhete> bilhetes = new ArrayList<>();

        for (int tamanho = 1; tamanho <= 4; tamanho++) {

            for (int i = 0; i < quantidades[tamanho - 1]; i++) {

                List<Voo> percurso = gerarPercurso(
                        disponiveis, tamanho);

                Cliente cliente = clientes.get(
                        random.nextInt(clientes.size()));

                Bilhete bilhete = agencia.gerarBilhete(
                        cliente, percurso);

                if (bilhete == null) {
                    throw new IllegalStateException(
                            "Percurso rejeitado pela agencia.");
                }

                bilhetes.add(bilhete);
            }
        }

        Collections.shuffle(bilhetes, random);

        return bilhetes;
    }

    private List<Voo> gerarPercurso(List<Voo> voos, int tamanho) {

        List<Cidade> cidades = new ArrayList<>(
                Rota.cidadesAtendidas());

        Collections.shuffle(cidades, random);

        for (Cidade cidade : cidades) {

            List<Voo> percurso = new ArrayList<>();

            if (buscarPercurso(voos, percurso, cidade, tamanho)) {
                return percurso;
            }
        }

        throw new IllegalStateException(
                "Nao ha percurso valido com " + tamanho + " voo(s).");
    }

    private boolean buscarPercurso(
            List<Voo> voos,
            List<Voo> percurso,
            Cidade origem,
            int tamanho) {

        if (percurso.size() == tamanho) {
            return true;
        }

        List<Voo> candidatos = new ArrayList<>();

        for (Voo voo : voos) {

            if (voo.getOrigem() != origem
                    || percurso.contains(voo)) {
                continue;
            }

            if (!percurso.isEmpty()) {

                Voo anterior = percurso.get(percurso.size() - 1);

                if (!voo.getData().equals(anterior.getData())
                        && !voo.getData().equals(
                                anterior.getData().plusDays(1))) {
                    continue;
                }
            }

            candidatos.add(voo);
        }

        Collections.shuffle(candidatos, random);

        for (Voo voo : candidatos) {

            percurso.add(voo);

            if (buscarPercurso(
                    voos, percurso, voo.getDestino(), tamanho)) {
                return true;
            }

            percurso.remove(percurso.size() - 1);
        }

        return false;
    }
}
