import java.math.BigDecimal;

/**
 * TESTES DA VERSÃO REVISADA.
 *
 * Cada teste mostra: o que eu esperava, o que deu e se PASSOU ou FALHOU.
 * Os testes R05, R06, R07, R09, R11, R15, R16 e R18 esperam um ERRO
 * (IllegalArgumentException). Se o código der erro, PASSOU. Se retornar valor, FALHOU.
 * Comparo BigDecimal com compareTo (não com == nem equals).
 * Cada teste usa um objeto novo, pra um não atrapalhar o outro.
 */
public class TesteRevisado {

    public static void main(String[] args) {

        System.out.println("R01 - calcularAcrescimo PIX, 100, 1 parcela");
        System.out.println("Esperado: 0");
        try {
            BigDecimal r = new ProcessadorPedidos().calcularAcrescimo("PIX", new BigDecimal("100"), 1);
            System.out.println("Obtido: " + r);
            if (r.compareTo(new BigDecimal("0")) == 0) {
                System.out.println("Situacao: PASSOU");
            } else {
                System.out.println("Situacao: FALHOU");
            }
        } catch (Exception e) {
            System.out.println("Obtido: excecao " + e.getClass().getSimpleName());
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        System.out.println("R02 - calcularAcrescimo CREDITO, 100, 3 parcelas");
        System.out.println("Esperado: 8.00");
        try {
            BigDecimal r = new ProcessadorPedidos().calcularAcrescimo("CREDITO", new BigDecimal("100"), 3);
            System.out.println("Obtido: " + r);
            if (r.compareTo(new BigDecimal("8.00")) == 0) {
                System.out.println("Situacao: PASSOU");
            } else {
                System.out.println("Situacao: FALHOU");
            }
        } catch (Exception e) {
            System.out.println("Obtido: excecao " + e.getClass().getSimpleName());
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        System.out.println("R03 - calcularAcrescimo CREDITO, 100, 1 parcela");
        System.out.println("Esperado: 3.00");
        try {
            BigDecimal r = new ProcessadorPedidos().calcularAcrescimo("CREDITO", new BigDecimal("100"), 1);
            System.out.println("Obtido: " + r);
            if (r.compareTo(new BigDecimal("3.00")) == 0) {
                System.out.println("Situacao: PASSOU");
            } else {
                System.out.println("Situacao: FALHOU");
            }
        } catch (Exception e) {
            System.out.println("Obtido: excecao " + e.getClass().getSimpleName());
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        System.out.println("R04 - calcularAcrescimo CREDITO, 100, 2 parcelas (limite)");
        System.out.println("Esperado: 8.00");
        try {
            BigDecimal r = new ProcessadorPedidos().calcularAcrescimo("CREDITO", new BigDecimal("100"), 2);
            System.out.println("Obtido: " + r);
            if (r.compareTo(new BigDecimal("8.00")) == 0) {
                System.out.println("Situacao: PASSOU");
            } else {
                System.out.println("Situacao: FALHOU");
            }
        } catch (Exception e) {
            System.out.println("Obtido: excecao " + e.getClass().getSimpleName());
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        System.out.println("R08 - calcularAcrescimo 'pix' minusculo (normalizado)");
        System.out.println("Esperado: 0");
        try {
            BigDecimal r = new ProcessadorPedidos().calcularAcrescimo("pix", new BigDecimal("100"), 1);
            System.out.println("Obtido: " + r);
            if (r.compareTo(new BigDecimal("0")) == 0) {
                System.out.println("Situacao: PASSOU");
            } else {
                System.out.println("Situacao: FALHOU");
            }
        } catch (Exception e) {
            System.out.println("Obtido: excecao " + e.getClass().getSimpleName());
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        System.out.println("R10 - processar [50, 30], PIX");
        System.out.println("Esperado: 80.00");
        try {
            BigDecimal r = new ProcessadorPedidos().processar(new double[]{50, 30}, "PIX", false, 1);
            System.out.println("Obtido: " + r);
            if (r.compareTo(new BigDecimal("80.00")) == 0) {
                System.out.println("Situacao: PASSOU");
            } else {
                System.out.println("Situacao: FALHOU");
            }
        } catch (Exception e) {
            System.out.println("Obtido: excecao " + e.getClass().getSimpleName());
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        System.out.println("R12 - processar [200], CREDITO, VIP, 3 parcelas");
        System.out.println("Esperado: 194.40");
        try {
            BigDecimal r = new ProcessadorPedidos().processar(new double[]{200}, "CREDITO", true, 3);
            System.out.println("Obtido: " + r);
            if (r.compareTo(new BigDecimal("194.40")) == 0) {
                System.out.println("Situacao: PASSOU");
            } else {
                System.out.println("Situacao: FALHOU");
            }
        } catch (Exception e) {
            System.out.println("Obtido: excecao " + e.getClass().getSimpleName());
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        System.out.println("R13 - processar [100], PIX, VIP (limite, sem desconto)");
        System.out.println("Esperado: 100.00");
        try {
            BigDecimal r = new ProcessadorPedidos().processar(new double[]{100}, "PIX", true, 1);
            System.out.println("Obtido: " + r);
            if (r.compareTo(new BigDecimal("100.00")) == 0) {
                System.out.println("Situacao: PASSOU");
            } else {
                System.out.println("Situacao: FALHOU");
            }
        } catch (Exception e) {
            System.out.println("Obtido: excecao " + e.getClass().getSimpleName());
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        System.out.println("R14 - processar [100.01], PIX, VIP (com desconto)");
        System.out.println("Esperado: 90.01");
        try {
            BigDecimal r = new ProcessadorPedidos().processar(new double[]{100.01}, "PIX", true, 1);
            System.out.println("Obtido: " + r);
            if (r.compareTo(new BigDecimal("90.01")) == 0) {
                System.out.println("Situacao: PASSOU");
            } else {
                System.out.println("Situacao: FALHOU");
            }
        } catch (Exception e) {
            System.out.println("Obtido: excecao " + e.getClass().getSimpleName());
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        System.out.println("R05 - calcularAcrescimo BOLETO (forma invalida)");
        System.out.println("Esperado: IllegalArgumentException");
        try {
            Object r = new ProcessadorPedidos().calcularAcrescimo("BOLETO", new BigDecimal("100"), 1);
            System.out.println("Obtido: retornou " + r);
            System.out.println("Situacao: FALHOU");
        } catch (IllegalArgumentException e) {
            System.out.println("Obtido: IllegalArgumentException (" + e.getMessage() + ")");
            System.out.println("Situacao: PASSOU");
        }
        System.out.println();

        System.out.println("R06 - calcularAcrescimo pagamento null");
        System.out.println("Esperado: IllegalArgumentException");
        try {
            Object r = new ProcessadorPedidos().calcularAcrescimo(null, new BigDecimal("100"), 1);
            System.out.println("Obtido: retornou " + r);
            System.out.println("Situacao: FALHOU");
        } catch (IllegalArgumentException e) {
            System.out.println("Obtido: IllegalArgumentException (" + e.getMessage() + ")");
            System.out.println("Situacao: PASSOU");
        }
        System.out.println();

        System.out.println("R07 - calcularAcrescimo parcelas = 0");
        System.out.println("Esperado: IllegalArgumentException");
        try {
            Object r = new ProcessadorPedidos().calcularAcrescimo("CREDITO", new BigDecimal("100"), 0);
            System.out.println("Obtido: retornou " + r);
            System.out.println("Situacao: FALHOU");
        } catch (IllegalArgumentException e) {
            System.out.println("Obtido: IllegalArgumentException (" + e.getMessage() + ")");
            System.out.println("Situacao: PASSOU");
        }
        System.out.println();

        System.out.println("R09 - processar lista vazia");
        System.out.println("Esperado: IllegalArgumentException");
        try {
            Object r = new ProcessadorPedidos().processar(new double[]{}, "PIX", false, 1);
            System.out.println("Obtido: retornou " + r);
            System.out.println("Situacao: FALHOU");
        } catch (IllegalArgumentException e) {
            System.out.println("Obtido: IllegalArgumentException (" + e.getMessage() + ")");
            System.out.println("Situacao: PASSOU");
        }
        System.out.println();

        System.out.println("R11 - processar [50, -10] (preco negativo)");
        System.out.println("Esperado: IllegalArgumentException");
        try {
            Object r = new ProcessadorPedidos().processar(new double[]{50, -10}, "PIX", false, 1);
            System.out.println("Obtido: retornou " + r);
            System.out.println("Situacao: FALHOU");
        } catch (IllegalArgumentException e) {
            System.out.println("Obtido: IllegalArgumentException (" + e.getMessage() + ")");
            System.out.println("Situacao: PASSOU");
        }
        System.out.println();

        System.out.println("R15 - processar precos null");
        System.out.println("Esperado: IllegalArgumentException");
        try {
            Object r = new ProcessadorPedidos().processar(null, "PIX", false, 1);
            System.out.println("Obtido: retornou " + r);
            System.out.println("Situacao: FALHOU");
        } catch (IllegalArgumentException e) {
            System.out.println("Obtido: IllegalArgumentException (" + e.getMessage() + ")");
            System.out.println("Situacao: PASSOU");
        }
        System.out.println();

        System.out.println("R16 - processar pagamento null");
        System.out.println("Esperado: IllegalArgumentException");
        try {
            Object r = new ProcessadorPedidos().processar(new double[]{50}, null, false, 1);
            System.out.println("Obtido: retornou " + r);
            System.out.println("Situacao: FALHOU");
        } catch (IllegalArgumentException e) {
            System.out.println("Obtido: IllegalArgumentException (" + e.getMessage() + ")");
            System.out.println("Situacao: PASSOU");
        }
        System.out.println();

        System.out.println("R18 - processar preco NaN");
        System.out.println("Esperado: IllegalArgumentException");
        try {
            Object r = new ProcessadorPedidos().processar(new double[]{Double.NaN}, "PIX", false, 1);
            System.out.println("Obtido: retornou " + r);
            System.out.println("Situacao: FALHOU");
        } catch (IllegalArgumentException e) {
            System.out.println("Obtido: IllegalArgumentException (" + e.getMessage() + ")");
            System.out.println("Situacao: PASSOU");
        }
        System.out.println();

        System.out.println("R17 - estado preservado apos chamada invalida");
        System.out.println("Esperado: ultimoTotal continua 50.00");
        ProcessadorPedidos p = new ProcessadorPedidos();
        p.processar(new double[]{50}, "PIX", false, 1);
        try {
            p.processar(null, "PIX", false, 1);
        } catch (IllegalArgumentException e) {
            System.out.println("(2a chamada rejeitada, como esperado)");
        }
        System.out.println("Obtido: " + p.getUltimoTotal());
        if (p.getUltimoTotal().compareTo(new BigDecimal("50.00")) == 0) {
            System.out.println("Situacao: PASSOU");
        } else {
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        System.out.println("===== FIM =====");
    }
}