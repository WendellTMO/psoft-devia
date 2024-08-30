package com.ufcg.psoft.commerce.service.pagamento;

import com.ufcg.psoft.commerce.dto.pagamento.PagamentoResponseDTO;
import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;

public interface PagamentoService {

    PagamentoResponseDTO criarPagamento(MetodoPagamentoEnum metodoPagamentoEnum, double valor);

    void mudarMetodoPagamento(MetodoPagamentoEnum metodoPagamentoEnum);

    double getValorFinal(double valor);
}
