import java.time.LocalDate;

// Desenvolvido com apoio de Copilot SDK no VS Code (versão do agente não informada).
public class ClienteRegular implements IPerfil {

    @Override
    public double calcularDesconto(Cliente cliente, LocalDate dataCompra) {
        if (cliente == null || dataCompra == null) {
            throw new IllegalArgumentException("Cliente e data da compra são obrigatórios.");
        }
        int numeroDoBilhete = cliente.getHistorico().size() + 1;
        if (numeroDoBilhete % 5 == 0) {
            return 0.13;
        }
        return 0.0;
    }
}
