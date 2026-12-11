import java.time.LocalDate;

public class BilheteRegular extends Bilhete {

    public BilheteRegular(Cliente cliente) {
        super(cliente);
    }

    public BilheteRegular(Cliente cliente, LocalDate dataCompra) {
        super(cliente, dataCompra);
    }

    @Override
    protected int limiteDeVoos() {
        return Integer.MAX_VALUE;
    }

    @Override
    protected double descontoDoTipo() {
        return 0.0;
    }
}
