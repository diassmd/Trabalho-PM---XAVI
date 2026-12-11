import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RotaTest {

    @Test
    void codigoJuntaCodigosDeOrigemEDestino() {
        Rota rota = new Rota(Cidade.BELO_HORIZONTE, Cidade.RECIFE);

        assertEquals("1350", rota.getCodigo());
        assertEquals("Belo Horizonte -> Recife", rota.getRotaCompleta());
    }

    @Test
    void rejeitaOrigemIgualAoDestinoENulos() {
        assertThrows(IllegalArgumentException.class, () -> new Rota(Cidade.NATAL, Cidade.NATAL));
        assertThrows(IllegalArgumentException.class, () -> new Rota(null, Cidade.NATAL));
        assertThrows(IllegalArgumentException.class, () -> new Rota(Cidade.NATAL, null));
    }

    @Test
    void rotasComMesmasCidadesSaoIguais() {
        assertEquals(Rota.criarRota(Cidade.NATAL, Cidade.RECIFE), new Rota(Cidade.NATAL, Cidade.RECIFE));
        assertNotEquals(new Rota(Cidade.NATAL, Cidade.RECIFE), new Rota(Cidade.RECIFE, Cidade.NATAL));
    }

    @Test
    void atendeSeisCidades() {
        assertEquals(6, Rota.cidadesAtendidas().size());
    }
}
