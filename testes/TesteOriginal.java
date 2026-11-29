
public class TesteOriginal {

    public static void main(String[] args) {

        System.out.println("===== TESTES DE calcularAcrescimo =====");

        ProcessadorPedidos p1 = new ProcessadorPedidos();
        double r1 = p1.calcularAcrescimo("PIX", 100, 1);
        System.out.println("CT01 - PIX, 100, 1 parcela");
        System.out.println("Esperado: 0.0");
        System.out.println("Obtido: " + r1);
        if (Math.abs(r1 - 0.0) < 0.0001) {
            System.out.println("Situacao: PASSOU");
        } else {
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        ProcessadorPedidos p2 = new ProcessadorPedidos();
        double r2 = p2.calcularAcrescimo("CREDITO", 100, 3);
        System.out.println("CT02 - CREDITO, 100, 3 parcelas");
        System.out.println("Esperado: 8.0");
        System.out.println("Obtido: " + r2);
        if (Math.abs(r2 - 8.0) < 0.0001) {
            System.out.println("Situacao: PASSOU");
        } else {
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        ProcessadorPedidos p3 = new ProcessadorPedidos();
        double r3 = p3.calcularAcrescimo("CREDITO", 100, 1);
        System.out.println("CT03 - CREDITO, 100, 1 parcela");
        System.out.println("Esperado: 3.0");
        System.out.println("Obtido: " + r3);
        if (Math.abs(r3 - 3.0) < 0.0001) {
            System.out.println("Situacao: PASSOU");
        } else {
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        ProcessadorPedidos p4 = new ProcessadorPedidos();
        double r4 = p4.calcularAcrescimo("CREDITO", 100, 2);
        System.out.println("CT04 - CREDITO, 100, 2 parcelas (limite)");
        System.out.println("Esperado: 8.0");
        System.out.println("Obtido: " + r4);
        if (Math.abs(r4 - 8.0) < 0.0001) {
            System.out.println("Situacao: PASSOU");
        } else {
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        // BOLETO: o correto seria rejeitar. O legado retorna 0, entao deve FALHAR.
        ProcessadorPedidos p5 = new ProcessadorPedidos();
        double r5 = p5.calcularAcrescimo("BOLETO", 100, 1);
        System.out.println("CT05 - BOLETO (forma invalida)");
        System.out.println("Esperado: erro/excecao, pois BOLETO nao existe");
        System.out.println("Obtido: " + r5 + " (nao lancou excecao)");
        System.out.println("Situacao: FALHOU (o legado aceita forma invalida)");
        System.out.println();

        System.out.println("===== TESTES DE processar =====");

        ProcessadorPedidos p7 = new ProcessadorPedidos();
        double[] precos7 = {};
        boolean r7 = p7.processar(precos7, "PIX", false, 1);
        System.out.println("CT07 - lista de precos vazia");
        System.out.println("Esperado: false (pedido vazio nao deveria ser aprovado)");
        System.out.println("Obtido: " + r7 + " | total: " + p7.getUltimoTotal());
        if (r7 == false) {
            System.out.println("Situacao: PASSOU");
        } else {
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        ProcessadorPedidos p8 = new ProcessadorPedidos();
        double[] precos8 = {50, 30};
        boolean r8 = p8.processar(precos8, "PIX", false, 1);
        System.out.println("CT08 - precos 50 e 30, PIX");
        System.out.println("Esperado: true, total 80.0");
        System.out.println("Obtido: " + r8 + " | total: " + p8.getUltimoTotal());
        if (r8 == true && Math.abs(p8.getUltimoTotal() - 80.0) < 0.0001) {
            System.out.println("Situacao: PASSOU");
        } else {
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        ProcessadorPedidos p9 = new ProcessadorPedidos();
        double[] precos9 = {50, -10};
        boolean r9 = p9.processar(precos9, "PIX", false, 1);
        System.out.println("CT09 - precos 50 e -10 (negativo)");
        System.out.println("Esperado: false (preco negativo e invalido)");
        System.out.println("Obtido: " + r9 + " | total: " + p9.getUltimoTotal());
        if (r9 == false) {
            System.out.println("Situacao: PASSOU");
        } else {
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        ProcessadorPedidos p10 = new ProcessadorPedidos();
        double[] precos10 = {200};
        boolean r10 = p10.processar(precos10, "CREDITO", true, 3);
        System.out.println("CT10 - 200, CREDITO, VIP, 3 parcelas");
        System.out.println("Esperado: true, total 194.4");
        System.out.println("Obtido: " + r10 + " | total: " + p10.getUltimoTotal());
        if (r10 == true && Math.abs(p10.getUltimoTotal() - 194.4) < 0.0001) {
            System.out.println("Situacao: PASSOU");
        } else {
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        ProcessadorPedidos p11 = new ProcessadorPedidos();
        double[] precos11 = {100};
        p11.processar(precos11, "PIX", true, 1);
        System.out.println("CT11 - 100, PIX, VIP (limite, sem desconto)");
        System.out.println("Esperado: total 100.0");
        System.out.println("Obtido: total " + p11.getUltimoTotal());
        if (Math.abs(p11.getUltimoTotal() - 100.0) < 0.0001) {
            System.out.println("Situacao: PASSOU");
        } else {
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        ProcessadorPedidos p12 = new ProcessadorPedidos();
        double[] precos12 = {100.01};
        p12.processar(precos12, "PIX", true, 1);
        System.out.println("CT12 - 100.01, PIX, VIP (com desconto)");
        System.out.println("Esperado: total 90.009");
        System.out.println("Obtido: total " + p12.getUltimoTotal());
        if (Math.abs(p12.getUltimoTotal() - 90.009) < 0.0001) {
            System.out.println("Situacao: PASSOU");
        } else {
            System.out.println("Situacao: FALHOU");
        }
        System.out.println();

        // CT13: o correto seria lancar excecao. O legado engole e retorna false.
        ProcessadorPedidos p13 = new ProcessadorPedidos();
        boolean r13 = p13.processar(null, "PIX", false, 1);
        System.out.println("CT13 - precos null");
        System.out.println("Esperado: erro/excecao");
        System.out.println("Obtido: " + r13 + " (sem erro, a excecao foi engolida)");
        System.out.println("Situacao: FALHOU (o legado esconde o erro)");
        System.out.println();

        // CT14: idem, pagamento null
        ProcessadorPedidos p14 = new ProcessadorPedidos();
        double[] precos14 = {50};
        boolean r14 = p14.processar(precos14, null, false, 1);
        System.out.println("CT14 - pagamento null");
        System.out.println("Esperado: erro/excecao");
        System.out.println("Obtido: " + r14 + " (sem erro, a excecao foi engolida)");
        System.out.println("Situacao: FALHOU (o legado esconde o erro)");
        System.out.println();

        // CT15: a 1a chamada aprova; a 2a e invalida e deveria retornar false
        ProcessadorPedidos p15 = new ProcessadorPedidos();
        double[] precosOk = {50};
        p15.processar(precosOk, "PIX", false, 1);
        boolean r15 = p15.processar(null, "PIX", false, 1);
        System.out.println("CT15 - 1a chamada valida, 2a chamada com precos null");
        System.out.println("Esperado: false na 2a chamada");
        System.out.println("Obtido na 2a chamada: " + r15);
        if (r15 == false) {
            System.out.println("Situacao: PASSOU");
        } else {
            System.out.println("Situacao: FALHOU (estado 'aprovado' vazou da 1a chamada)");
        }
        System.out.println();

        System.out.println("===== FIM =====");
    }
}

