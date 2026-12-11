import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public abstract class Bilhete {

    private static final double PESO_MAIS_CARO = 0.60;
    private static final double PESO_SEGUNDO_MAIS_CARO = 0.40;
    private static final double PESO_ADICIONAL = 0.10;

    private final Cliente cliente;
    private final List<Voo> voos;
    private final LocalDate dataCompra;
    private Double descontoPerfilFixado;

    protected Bilhete(Cliente cliente) {
        this(cliente, LocalDate.now());
    }

    protected Bilhete(Cliente cliente, LocalDate dataCompra) {
        this.cliente = Objects.requireNonNull(cliente, "Cliente obrigatório.");
        this.dataCompra = Objects.requireNonNull(dataCompra, "Data de compra obrigatória.");
        this.voos = new ArrayList<>();
    }

    protected abstract int limiteDeVoos();

    protected abstract double descontoDoTipo();

    public LocalDate getDataCompra() {
        return dataCompra;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<Voo> getVoos() {
        return Collections.unmodifiableList(voos);
    }

    public boolean aceitaMaisVoos() {
        return voos.size() < limiteDeVoos();
    }

    public boolean adicionarVoo(Voo voo) {
        if (voo == null || !aceitaMaisVoos()) {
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

    public String getItinerario() {
        if (voos.isEmpty()) {
            return "(sem voos)";
        }
        StringBuilder sb = new StringBuilder(getOrigem().getNome());
        for (Voo voo : voos) {
            sb.append(" -> ").append(voo.getDestino().getNome());
        }
        return sb.toString();
    }

    void fixarDescontoPerfil(double desconto) {
        if (descontoPerfilFixado == null) {
            descontoPerfilFixado = desconto;
        }
    }

    public double getDescontoPerfil() {
        if (descontoPerfilFixado != null) {
            return descontoPerfilFixado;
        }
        return cliente.calcularDesconto(dataCompra);
    }

    public double calcularPrecoVenda() {
        return calcularPrecoBase()
                * fatorPrazo()
                * (1 - descontoDoTipo())
                * (1 - getDescontoPerfil());
    }

    protected double calcularPrecoBase() {
        if (voos.isEmpty()) {
            return 0.0;
        }
        if (voos.size() == 1) {
            return voos.get(0).getPrecoBase();
        }

        List<Double> precos = new ArrayList<>();
        for (Voo voo : voos) {
            precos.add(voo.getPrecoBase());
        }
        precos.sort(Comparator.reverseOrder());

        double total = PESO_MAIS_CARO * precos.get(0) + PESO_SEGUNDO_MAIS_CARO * precos.get(1);
        for (int i = 2; i < precos.size(); i++) {
            total += PESO_ADICIONAL * precos.get(i);
        }
        return total;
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
        String tipo = getClass().getSimpleName();
        if (voos.isEmpty()) {
            return tipo + ": sem voos";
        }
        return tipo + ": " + getItinerario()
                + " | Voos: " + voos.size()
                + " | Valor total: " + Moeda.formatar(calcularPrecoVenda());
    }
}
