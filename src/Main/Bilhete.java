import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Bilhete {

    private Cliente cliente;
    private List<Voo> voos;
    private LocalDate dataCompra;

    public Bilhete(Cliente cliente) {
        this(cliente, LocalDate.now());
    }

    public Bilhete(Cliente cliente, LocalDate dataCompra) {
        this.cliente = cliente;
        this.voos = new ArrayList<>();
        this.dataCompra = dataCompra;
    }

    public LocalDate getDataCompra() {
        return dataCompra;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<Voo> getVoos() {
        return voos;
    }

    public boolean adicionarVoo(Voo voo) {
        if (voo == null) {
            return false;
        }

        if (voos.isEmpty()) {
            voos.add(voo);
            return true;
        }

        Voo ultimoVoo = voos.get(voos.size() - 1);

        boolean conexaoValida = ultimoVoo.getDestino().equals(voo.getOrigem());

        boolean dataValida = ultimoVoo.getData().equals(voo.getData())
                || ultimoVoo.getData().plusDays(1).equals(voo.getData());

        if (conexaoValida && dataValida) {
            voos.add(voo);
            return true;
        }

        return false;
    }

    public Cidade getOrigem() {
        if (voos.isEmpty()) {
            return null;
        }
        return voos.get(0).getOrigem();
    }

    public Cidade getDestino() {
        if (voos.isEmpty()) {
            return null;
        }
        return voos.get(voos.size() - 1).getDestino();
    }

    public double calcularPrecoVenda() {
        double total = 0.0;
        for (Voo voo : voos) {
            total += voo.getPrecoBase();
        }
        return total * fatorPrazo();
    }

    private double fatorPrazo() {
        if (voos.isEmpty()) {
            return 1.0;
        }
        long dias = ChronoUnit.DAYS.between(dataCompra, voos.get(0).getData());
        if (dias >= 120) {
            return 0.92;
        }
        if (dias >= 90) {
            return 0.95;
        }
        if (dias < 7) {
            return 1.10;
        }
        return 1.0;
    }

    @Override
    public String toString() {
        return "Bilhete: " + getOrigem().getNome() + " -> " + getDestino().getNome()
                + " | Voos: " + voos.size()
                + " | Valor total: R$ " + calcularPrecoVenda();
    }
}