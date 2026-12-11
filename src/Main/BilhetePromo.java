import java.time.LocalDate;

/** Bilhete promocional: no máximo 2 voos e 20% de desconto sobre o preço com prazo. */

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
    protected int limiteDeVoos() {
        return MAX_VOOS;
    }

    @Override
    public double calcularPrecoVenda() {
        return calcularPrecoComPrazo() * (1 - DESCONTO);
    }
}
