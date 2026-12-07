import java.time.LocalDate;

public interface IPerfil {

    double calcularDesconto(Cliente cliente, LocalDate dataCompra);
}
