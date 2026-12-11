import java.time.LocalDate;

public class ClienteRegular implements IPerfil {

    private static final int SERIE_FIDELIDADE = 5;
    private static final double DESCONTO_FIDELIDADE = 0.13;

    @Override
    public double calcularDesconto(Cliente cliente, LocalDate dataCompra) {
        if (cliente == null || dataCompra == null) {
            throw new IllegalArgumentException("Cliente e data da compra são obrigatórios.");
        }
        int numeroDoBilhete = cliente.getHistorico().size() + 1;
        if (numeroDoBilhete % SERIE_FIDELIDADE == 0) {
            return DESCONTO_FIDELIDADE;
        }
        return 0.0;
    }
}
