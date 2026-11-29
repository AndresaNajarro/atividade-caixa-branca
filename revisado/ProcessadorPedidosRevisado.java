/**
 * Versão revisada do ProcessadorPedidos.
 * Correções aplicadas:
 * - Validação de null e valores inválidos.
 * - Remoção do catch vazio (tratamento adequado de exceções).
 * - Uso de exceções para sinalizar erros de negócio.
 * - Uso de nomes mais descritivos e documentação.
 */
public class ProcessadorPedidosRevisado {
    private double ultimoTotal = 0;
    private boolean aprovado = false;

    /**
     * Calcula o acréscimo com base na forma de pagamento e número de parcelas.
     */
    public double calcularAcrescimo(String pagamento, double subtotal, int parcelas) {
        if (pagamento == null) {
            throw new IllegalArgumentException("Forma de pagamento não pode ser nula.");
        }
        if (parcelas < 1) {
            throw new IllegalArgumentException("O número de parcelas deve ser maior ou igual a 1.");
        }

        double acrescimo = 0;
        switch (pagamento.toUpperCase()) {
            case "PIX":
                acrescimo = 0;
                break;
            case "CREDITO":
                if (parcelas > 1) {
                    acrescimo = subtotal * 0.08;
                } else {
                    acrescimo = subtotal * 0.03;
                }
                break;
            default:
                throw new IllegalArgumentException("Forma de pagamento inválida: " + pagamento);
        }
        return acrescimo;
    }

    /**
     * Processa uma lista de preços e calcula o total do pedido.
     */
    public boolean processar(double[] precos, String pagamento, boolean vip, int parcelas) {
        if (precos == null || precos.length == 0) {
            throw new IllegalArgumentException("A lista de preços não pode ser nula ou vazia.");
        }
        for (double preco : precos) {
            if (preco < 0) {
                throw new IllegalArgumentException("Preço negativo não permitido: " + preco);
            }
        }

        double subtotal = 0;
        for (double preco : precos) {
            subtotal += preco;
        }

        if (vip && subtotal > 100) {
            subtotal = subtotal * 0.90;
        }

        double total = subtotal + calcularAcrescimo(pagamento, subtotal, parcelas);

        if (total >= 0) {
            ultimoTotal = total;
            aprovado = true;
        } else {
            aprovado = false;
        }

        return aprovado;
    }

    public double getUltimoTotal() {
        return ultimoTotal;
    }
}