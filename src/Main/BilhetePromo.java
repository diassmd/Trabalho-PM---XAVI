import java.time.LocalDate;

public class BilhetePromo extends Bilhete {

    private static final int MAX_VOOS = 2;
    private static final double DESCONTO = 0.20;

    public BilhetePromo(Cliente cliente) {
        super(cliente);
    }

    public BilhetePromo(Cliente cliente, LocalDate dataCompra) {
        super(cliente, dataCompra);
    }

    @Override
    public boolean adicionarVoo(Voo voo) {
        if (getVoos().size() >= MAX_VOOS) {
            return false;
        }
        return super.adicionarVoo(voo);
    }

    @Override
    public double calcularPrecoVenda() {
        return super.calcularPrecoVenda() * (1 - DESCONTO);
    }
}
