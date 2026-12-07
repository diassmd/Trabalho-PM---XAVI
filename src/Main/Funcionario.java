import java.time.LocalDate;

// Desenvolvido com apoio de Copilot SDK no VS Code (versão do agente não informada).
public class Funcionario implements IPerfil {

    @Override
    public double calcularDesconto(Cliente cliente, LocalDate dataCompra) {
        if (cliente == null || dataCompra == null) {
            throw new IllegalArgumentException("Cliente e data da compra são obrigatórios.");
        }
        return 0.90;
    }
}
