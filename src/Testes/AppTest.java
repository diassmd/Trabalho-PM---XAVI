import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class AppTest {

    private PrintStream saidaOriginal;
    private ByteArrayOutputStream captura;

    @BeforeEach
    void capturarSaida() {
        saidaOriginal = System.out;
        captura = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captura, true, java.nio.charset.StandardCharsets.UTF_8));
    }

    @AfterEach
    void restaurarSaida() {
        System.setOut(saidaOriginal);
    }

    private String executar(String... linhas) {
        new App(new Scanner(String.join("\n", linhas) + "\n")).executar();
        return captura.toString(java.nio.charset.StandardCharsets.UTF_8);
    }

    @Test
    void fluxoManualCompletoComDescontoDeFuncionario() {
        String data = LocalDate.now().plusDays(10).toString();
        String saida = executar(
                "1", "Ana", "Lima", "2",
                "3", "1", data, "1000",
                "6", "1", "1", "1", "2", data, "1",
                "7", "1", "1", "S",
                "9", "1", "1",
                "9", "3",
                "0", "0");

        assertTrue(saida.contains("Cliente cadastrado com sucesso"));
        assertTrue(saida.contains("Voo cadastrado com sucesso"));
        assertTrue(saida.contains("Bilhete criado com sucesso"));
        assertTrue(saida.contains("Desconto de perfil aplicado: 90%"));
        assertTrue(saida.contains("Compra realizada com sucesso"));
        assertTrue(saida.contains("Total gasto: R$ 100,00"));
        assertTrue(saida.contains("Total arrecadado: R$ 100,00"));
        assertTrue(saida.contains("Comissão (6%): R$ 6,00"));
        assertTrue(saida.contains("Encerrando o sistema"));
    }

    @Test
    void bilhetePromoParaDepoisDoSegundoVoo() {
        String data = LocalDate.now().plusDays(10).toString();
        String saida = executar(
                "1", "Ana", "Lima", "1",
                "3", "1", data, "500",
                "3", "6", data, "300",
                "6", "1", "2", "1", "2", data, "1", "1",
                "0");

        assertTrue(saida.contains("Limite de voos do bilhete atingido"));
        assertTrue(saida.contains("BilhetePromo"));
    }

    @Test
    void geracaoAutomaticaDeVoosEBilhetesEVendaParaRelatorios() {
        String saida = executar(
                "1", "Ana", "Lima", "1",
                "1", "Bruno", "Costa", "3",
                "4",
                "8", "S",
                "9", "4", "9", "3", "9", "0",
                "0");

        assertTrue(saida.contains("voos gerados para os próximos 50 dias em 25 rotas"));
        assertTrue(saida.contains("1000 bilhetes gerados com sucesso"));
        assertTrue(saida.contains("de 1000 bilhetes vendidos"));
        assertTrue(saida.contains("Os 5 clientes com maior gasto"));
        assertTrue(saida.contains("1º "));
        assertTrue(saida.contains("Bilhetes vendidos: 1000"));
    }

    @Test
    void gerarBilhetesSemVoosNaoEncerraOPrograma() {
        String saida = executar(
                "1", "Ana", "Lima", "1",
                "8",
                "0");

        assertTrue(saida.contains("Erro: Informe voos validos."));
        assertTrue(saida.contains("Encerrando o sistema"));
    }

    @Test
    void entradasInvalidasNaoDerrubamOPrograma() {
        String saida = executar("abc", "99", "9", "x", "0", "3", "1", "2026-99-99", "0");

        assertTrue(saida.contains("Entrada inválida"));
        assertTrue(saida.contains("Opção inválida"));
        assertTrue(saida.contains("Data inválida"));
        assertTrue(saida.contains("Encerrando o sistema"));
    }

    @Test
    void fimDaEntradaEncerraSemErro() {
        String saida = executar("1", "Ana");

        assertTrue(saida.contains("Entrada encerrada"));
    }

    @Test
    void clienteSemNomeEhRejeitado() {
        String saida = executar("1", "", "Lima", "1", "0");

        assertTrue(saida.contains("Nome não pode ser vazio"));
    }
}
