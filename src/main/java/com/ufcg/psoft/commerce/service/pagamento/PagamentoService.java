package com.ufcg.psoft.commerce.service.pagamento;

import com.ufcg.psoft.commerce.model.Pedido;

public interface PagamentoService {
    void pagar(Pedido pedido);
    double calcularValorFinal(Pedido pedido);
}
