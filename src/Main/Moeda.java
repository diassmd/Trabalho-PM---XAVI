import java.util.Locale;

public final class Moeda {

    private static final Locale BR = Locale.forLanguageTag("pt-BR");

    private Moeda() {
    }

    public static String formatar(double valor) {
        return String.format(BR, "R$ %,.2f", valor);
    }
}
