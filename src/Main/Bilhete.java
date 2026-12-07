import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Desenvolvido com apoio de Copilot SDK no VS Code (versão do agente não informada).
public class Bilhete {

    private Cliente cliente;
    private List<Voo> voos;
    private Double precoVenda;

    public Bilhete(Cliente cliente) {
        this.cliente = cliente;
        this.voos = new ArrayList<>();
        this.precoVenda = null;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<Voo> getVoos() {
        return voos;
    }

    public boolean adicionarVoo(Voo voo) {
        if (voo == null) {
            return false;
        }

        // Se o bilhete está vazio, o primeiro voo é sempre aceito.
        if (voos.isEmpty()) {
            voos.add(voo);
            return true;
        }

        // Validação de conexão com o último voo já cadastrado.
        Voo ultimoVoo = voos.get(voos.size() - 1);

        boolean conexaoValida = ultimoVoo.getDestino().equals(voo.getOrigem());

        boolean dataValida = ultimoVoo.getData().equals(voo.getData())
                || ultimoVoo.getData().plusDays(1).equals(voo.getData());

        if (conexaoValida && dataValida) {
            voos.add(voo);
            return true;
        }

        return false;
    }

    public Cidade getOrigem() {
        if (voos.isEmpty()) {
            return null;
        }
        return voos.get(0).getOrigem();
    }

    public Cidade getDestino() {
        if (voos.isEmpty()) {
            return null;
        }
        return voos.get(voos.size() - 1).getDestino();
    }

    public double calcularPrecoBase() {
        double total = 0.0;
        for (Voo voo : voos) {
            total += voo.getPrecoBase();
        }
        return total;
    }

    public double calcularPrecoVenda() {
        if (precoVenda != null) {
            return precoVenda;
        }
        return calcularPrecoBase();
    }

    public void registrarPrecoVenda(IPerfil perfil, LocalDate dataCompra) {
        if (perfil == null) {
            throw new IllegalArgumentException("Perfil não pode ser nulo.");
        }
        if (dataCompra == null) {
            throw new IllegalArgumentException("Data da compra não pode ser nula.");
        }
        if (precoVenda != null) {
            throw new IllegalStateException("O preço de venda deste bilhete já foi registrado.");
        }

        double desconto = perfil.calcularDesconto(cliente, dataCompra);
        if (!Double.isFinite(desconto) || desconto < 0.0 || desconto > 1.0) {
            throw new IllegalArgumentException("A taxa de desconto deve estar entre 0.0 e 1.0.");
        }
        precoVenda = calcularPrecoBase() * (1.0 - desconto);
    }

    @Override
    public String toString() {
        return "Bilhete: " + getOrigem().getNome() + " -> " + getDestino().getNome()
                + " | Voos: " + voos.size()
                + " | Valor total: R$ " + calcularPrecoVenda();
    }
}