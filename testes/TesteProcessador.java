/**
 * Programa de testes para a versão revisada do ProcessadorPedidos.
 */
public class TesteProcessador {
    public static void main(String[] args) {
        ProcessadorPedidosRevisado p = new ProcessadorPedidosRevisado();
        int testesPassados = 0;
        int totalTestes = 0;

        System.out.println("=== INICIANDO TESTES DA VERSÃO REVISADA ===\n");

        // T1: PIX
        totalTestes++;
        double r1 = p.calcularAcrescimo("PIX", 100, 1);
        System.out.printf("T1 - PIX: Esperado 0.0 | Obtido: %.2f -> %s%n", r1, (r1 == 0.0 ? "PASSOU" : "FALHOU"));
        if (r1 == 0.0) testesPassados++;

        // T2: CREDITO com parcelas > 1
        totalTestes++;
        double r2 = p.calcularAcrescimo("CREDITO", 100, 2);
        System.out.printf("T2 - CREDITO 2x: Esperado 8.0 | Obtido: %.2f -> %s%n", r2, (r2 == 8.0 ? "PASSOU" : "FALHOU"));
        if (r2 == 8.0) testesPassados++;

        // T3: CREDITO com parcelas = 1
        totalTestes++;
        double r3 = p.calcularAcrescimo("CREDITO", 100, 1);
        System.out.printf("T3 - CREDITO 1x: Esperado 3.0 | Obtido: %.2f -> %s%n", r3, (r3 == 3.0 ? "PASSOU" : "FALHOU"));
        if (r3 == 3.0) testesPassados++;

        // T4: Forma de pagamento nula
        totalTestes++;
        try {
            p.calcularAcrescimo(null, 100, 1);
            System.out.println("T4 - Pagamento nulo: FALHOU (não lançou exceção)");
        } catch (IllegalArgumentException e) {
            System.out.println("T4 - Pagamento nulo: PASSOU (exceção lançada: " + e.getMessage() + ")");
            testesPassados++;
        }

        // T5: Forma de pagamento inválida
        totalTestes++;
        try {
            p.calcularAcrescimo("BOLETO", 100, 1);
            System.out.println("T5 - Pagamento inválido: FALHOU (não lançou exceção)");
        } catch (IllegalArgumentException e) {
            System.out.println("T5 - Pagamento inválido: PASSOU (exceção lançada: " + e.getMessage() + ")");
            testesPassados++;
        }

        // T6: Pedido normal
        totalTestes++;
        boolean r6 = p.processar(new double[]{50.0, 30.0}, "PIX", false, 1);
        System.out.printf("T6 - Pedido normal: Esperado true | Obtido: %b -> %s%n", r6, (r6 ? "PASSOU" : "FALHOU"));
        if (r6) testesPassados++;

        // T7: Cliente VIP com desconto
        totalTestes++;
        boolean r7 = p.processar(new double[]{120.0}, "PIX", true, 1);
        System.out.printf("T7 - VIP com desconto: Esperado true | Obtido: %b -> %s%n", r7, (r7 ? "PASSOU" : "FALHOU"));
        if (r7) testesPassados++;

        // T8: Array de precos nulo
        totalTestes++;
        try {
            p.processar(null, "PIX", false, 1);
            System.out.println("T8 - Precos nulo: FALHOU (não lançou exceção)");
        } catch (IllegalArgumentException e) {
            System.out.println("T8 - Precos nulo: PASSOU (exceção lançada: " + e.getMessage() + ")");
            testesPassados++;
        }

        // T9: Preço negativo
        totalTestes++;
        try {
            p.processar(new double[]{50.0, -10.0}, "PIX", false, 1);
            System.out.println("T9 - Preço negativo: FALHOU (não lançou exceção)");
        } catch (IllegalArgumentException e) {
            System.out.println("T9 - Preço negativo: PASSOU (exceção lançada: " + e.getMessage() + ")");
            testesPassados++;
        }

        // T10: Array vazio
        totalTestes++;
        try {
            p.processar(new double[]{}, "PIX", false, 1);
            System.out.println("T10 - Array vazio: FALHOU (não lançou exceção)");
        } catch (IllegalArgumentException e) {
            System.out.println("T10 - Array vazio: PASSOU (exceção lançada: " + e.getMessage() + ")");
            testesPassados++;
        }

        System.out.println("\n=== RESUMO ===");
        System.out.printf("Testes executados: %d | Passaram: %d | Falharam: %d%n", 
            totalTestes, testesPassados, (totalTestes - testesPassados));
    }
}