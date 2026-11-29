import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * VERSÃO REVISADA do ProcessadorPedidos.
 *
 * O que essa classe faz: soma os preços de um pedido, dá 10% de desconto
 * pra cliente VIP (se passar de 100) e soma o acréscimo da forma de pagamento.
 *
 * RESUMO DAS MUDANÇAS EM RELAÇÃO AO ORIGINAL:
 *  1. Tirei o catch vazio. Agora, se a entrada for ruim, o código avisa com erro.
 *  2. Tirei o atributo "aprovado". Ele nunca voltava pra false e dava resultado errado.
 *  3. Passei de double para BigDecimal, porque double erra conta com dinheiro.
 *  4. Agora valida tudo: null, lista vazia, preço negativo, parcelas e forma de pagamento.
 *  5. Troquei os números soltos (0.08, 0.90...) por constantes com nome.
 *  6. Apaguei o "if (total >= 0)", porque ele sempre dava verdadeiro.
 *  7. Coloquei comentários explicando cada parte.
 */
public class ProcessadorPedidos {

    // MUDANÇA: no original esses números ficavam soltos no meio do código
    // (0.08, 0.03, 0.90 e 100). Agora cada um tem um nome e fica fácil de achar.
    private static final BigDecimal LIMITE_VIP = new BigDecimal("100");
    private static final BigDecimal FATOR_VIP = new BigDecimal("0.90");      // 10% de desconto
    private static final BigDecimal TAXA_PARCELADO = new BigDecimal("0.08"); // 8%
    private static final BigDecimal TAXA_A_VISTA = new BigDecimal("0.03");   // 3%

    // MUDANÇA: era double, agora é BigDecimal (mais seguro pra dinheiro).
    // Também apaguei o "private boolean aprovado" que existia no original.
    private BigDecimal ultimoTotal = BigDecimal.ZERO;

    /**
     * Calcula o acréscimo da forma de pagamento.
     * PIX = sem acréscimo. CREDITO = 3% à vista ou 8% parcelado.
     * Se algo estiver inválido, lança IllegalArgumentException.
     */
    public BigDecimal calcularAcrescimo(String pagamento, BigDecimal subtotal, int parcelas) {

        // MUDANÇA: no original, pagamento null dava NullPointerException
        // dentro do switch. Agora eu verifico antes e dou uma mensagem clara.
        if (pagamento == null) {
            throw new IllegalArgumentException("pagamento obrigatorio");
        }

        // MUDANÇA: o original não validava o subtotal.
        if (subtotal == null || subtotal.signum() < 0) {
            throw new IllegalArgumentException("subtotal invalido");
        }

        // MUDANÇA: no original, parcelas 0 ou negativa caía na taxa de 3%
        // sem ninguém perceber. Agora é erro.
        if (parcelas < 1) {
            throw new IllegalArgumentException("parcelas deve ser >= 1");
        }

        // MUDANÇA: trim() tira espaços e toUpperCase() deixa tudo maiúsculo,
        // então "pix" e " PIX " passam a funcionar como "PIX".
        switch (pagamento.trim().toUpperCase()) {
            case "PIX":
                // MUDANÇA: retorno direto, sem a variável "acrescimo = 0" repetida.
                return BigDecimal.ZERO;

            case "CREDITO":
                // Mesma regra do original (mais de 1 parcela = 8%, senão 3%),
                // só que escrita numa linha só.
                BigDecimal taxa = parcelas > 1 ? TAXA_PARCELADO : TAXA_A_VISTA;
                return subtotal.multiply(taxa).setScale(2, RoundingMode.HALF_UP);

            default:
                // MUDANÇA MAIS IMPORTANTE DESSE MÉTODO: no original o default
                // retornava 0, então "BOLETO" era tratado como PIX sem erro.
                // Agora forma de pagamento desconhecida dá erro.
                throw new IllegalArgumentException("forma de pagamento nao suportada: " + pagamento);
        }
    }

    /**
     * Processa o pedido e devolve o total (com 2 casas decimais).
     * Se a entrada for inválida, lança IllegalArgumentException.
     *
     * MUDANÇA: no original retornava boolean (aprovado ou não).
     * Agora retorna o total direto. Se deu certo, vem o valor; se deu errado, vem erro.
     * Por isso os testes também mudaram.
     */
    public BigDecimal processar(double[] precos, String pagamento,
                                boolean vip, int parcelas) {

        // MUDANÇA: no original, precos null dava erro escondido pelo catch,
        // e lista vazia era "aprovada". Agora os dois casos viram erro.
        if (precos == null || precos.length == 0) {
            throw new IllegalArgumentException("pedido sem itens");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (double p : precos) {
            // MUDANÇA: no original, preço negativo era ignorado em silêncio e o
            // pedido passava com total errado. Agora é erro.
            // Também barra NaN e infinito, que o original deixava passar.
            if (Double.isNaN(p) || Double.isInfinite(p) || p < 0) {
                throw new IllegalArgumentException("preco invalido: " + p);
            }
            subtotal = subtotal.add(BigDecimal.valueOf(p));
        }

        // Regra mantida igual ao original: VIP com subtotal acima de 100
        // ganha 10% de desconto, e o desconto vem ANTES do acréscimo.
        if (vip && subtotal.compareTo(LIMITE_VIP) > 0) {
            subtotal = subtotal.multiply(FATOR_VIP);
        }

        // Se pagamento ou parcelas forem inválidos, o erro sobe daqui
        // e nada abaixo é executado (então o ultimoTotal não muda).
        BigDecimal total = subtotal.add(calcularAcrescimo(pagamento, subtotal, parcelas))
                .setScale(2, RoundingMode.HALF_UP);

        // MUDANÇA: o "if (total >= 0)" do original foi apagado, porque nunca
        // dava falso (subtotal e acréscimo nunca são negativos).
        //
        // MUDANÇA IMPORTANTE: só chega aqui se tudo deu certo. No original, o
        // "aprovado" ficava true pra sempre, e uma chamada com erro ainda
        // retornava true. Agora uma chamada com erro não mexe no estado.
        ultimoTotal = total;
        return total;
    }

    // MUDANÇA: retorna BigDecimal em vez de double.
    public BigDecimal getUltimoTotal() {
        return ultimoTotal;
    }
}