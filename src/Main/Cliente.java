import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Cliente {

    private static int proximoRegistro = 1;

    private final String nome;
    private final String sobrenome;
    private final int numeroRegistro;
    private final List<Bilhete> historico;
    private final IPerfil perfil;
    private final Map<Integer, Integer> comprasPorAno = new HashMap<>();

    public Cliente(String nome, String sobrenome) {
        this(nome, sobrenome, new ClienteRegular());
    }

    public Cliente(String nome, String sobrenome, IPerfil perfil) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser vazio.");
        }

        if (sobrenome == null || sobrenome.trim().isEmpty()) {
            throw new IllegalArgumentException("Sobrenome não pode ser vazio.");
        }

        this.perfil = Objects.requireNonNull(perfil, "Perfil obrigatório.");
        this.nome = nome;
        this.sobrenome = sobrenome;
        this.numeroRegistro = proximoRegistro++;
        this.historico = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    public String getSobrenome() {
        return sobrenome;
    }

    public int getNumeroRegistro() {
        return numeroRegistro;
    }

    public List<Bilhete> getHistorico() {
        return new ArrayList<>(historico);
    }

    public IPerfil getPerfil() {
        return perfil;
    }

    public String getNomePerfil() {
        return perfil.getClass().getSimpleName();
    }

    public int contarBilhetesPorAno(int ano) {
        return comprasPorAno.getOrDefault(ano, 0);
    }

    public double calcularDesconto(LocalDate dataCompra) {
        return perfil.calcularDesconto(this, dataCompra);
    }

    public double calcularDesconto() {
        return calcularDesconto(LocalDate.now());
    }

    public void adicionarBilhete(Bilhete bilhete) {
        if (bilhete == null || historico.contains(bilhete)) {
            return;
        }
        if (!equals(bilhete.getCliente())) {
            throw new IllegalArgumentException("O bilhete pertence a outro cliente.");
        }

        LocalDate dataCompra = bilhete.getDataCompra();
        bilhete.fixarDescontoPerfil(calcularDesconto(dataCompra));

        historico.add(bilhete);
        comprasPorAno.merge(dataCompra.getYear(), 1, Integer::sum);
    }

    public double calcularTotalGasto() {
        double total = 0.0;

        for (Bilhete bilhete : historico) {
            total += bilhete.calcularPrecoVenda();
        }

        return total;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }

        if (!(outro instanceof Cliente)) {
            return false;
        }

        Cliente cliente = (Cliente) outro;
        return numeroRegistro == cliente.numeroRegistro;
    }

    @Override
    public int hashCode() {
        return Objects.hash(numeroRegistro);
    }

    @Override
    public String toString() {
        return "Cliente: " + nome + " " + sobrenome
                + " | Registro: " + numeroRegistro
                + " | Perfil: " + getNomePerfil()
                + " | Bilhetes: " + historico.size()
                + " | Total gasto: " + Moeda.formatar(calcularTotalGasto());
    }
}
