import java.time.LocalDate;

public class Parente implements IPerfil {

    private static final double DESCONTO = 0.75;
    private static final int LIMITE_ANUAL = 2;

    @Override
    public double calcularDesconto(Cliente cliente, LocalDate dataCompra) {

        int quantidade = cliente.contarBilhetesPorAno(
                dataCompra.getYear());

        if (quantidade < LIMITE_ANUAL) {
            return DESCONTO;
        }

        return 0.0;
    }
}
