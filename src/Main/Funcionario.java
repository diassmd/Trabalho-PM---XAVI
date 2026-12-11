import java.time.LocalDate;

public class Funcionario implements IPerfil {

    private static final double DESCONTO = 0.90;

    @Override
    public double calcularDesconto(Cliente cliente, LocalDate dataCompra) {
        if (cliente == null || dataCompra == null) {
            throw new IllegalArgumentException("Cliente e data da compra são obrigatórios.");
        }
        return DESCONTO;
    }
}
