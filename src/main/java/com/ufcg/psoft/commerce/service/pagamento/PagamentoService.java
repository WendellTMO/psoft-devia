package com.ufcg.psoft.commerce.service.pagamento;

import com.ufcg.psoft.commerce.dto.pagamento.PagamentoPatchRequestDTO;
import com.ufcg.psoft.commerce.model.Pedido;

public interface PagamentoService {
    void pagar(Pedido pedido, PagamentoPatchRequestDTO pagamentoPatchRequestDTO);
    double calcularValorFinal(Pedido pedido);
}
