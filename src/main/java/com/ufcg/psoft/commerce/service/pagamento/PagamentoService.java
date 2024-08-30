package com.ufcg.psoft.commerce.service.pagamento;

import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;

public interface PagamentoService {
    void pagar(Pedido pedido);
    double calcularValorFinal(MetodoPagamentoEnum metodoPagamentoEnum, Pedido pedido);
}
