import java.time.LocalDate;

/** Bilhete padrão: sem limite de voos e sem desconto além do ajuste de prazo. */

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
    public double calcularPrecoVenda() {
        return calcularPrecoComPrazo();
    }
}
