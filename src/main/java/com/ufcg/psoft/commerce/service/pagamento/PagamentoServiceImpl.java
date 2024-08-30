package com.ufcg.psoft.commerce.service.pagamento;

import com.ufcg.psoft.commerce.model.MetodoPagamento;
import com.ufcg.psoft.commerce.model.MetodoPagamentoFactory;
import com.ufcg.psoft.commerce.model.Pagamento;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;
import com.ufcg.psoft.commerce.repository.PagamentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PagamentoServiceImpl implements PagamentoService {

    @Autowired
    MetodoPagamentoFactory metodoPagamentoFactory;

    @Autowired
    PagamentoRepository pagamentoRepository;

    @Override
    public double calcularValorFinal(MetodoPagamentoEnum metodoPagamentoEnum, Pedido pedido) {
        MetodoPagamento metodoPagamento = metodoPagamentoFactory.getMetodoPagamento(metodoPagamentoEnum);
        double valorTotal = pedido.getValorTotal();
        return metodoPagamento.getDesconto(valorTotal);
    }

    @Override
    public void pagar(Pedido pedido) {
        Pagamento pagamento = pedido.getPagamento();
        
        double valorFinal = calcularValorFinal(pagamento.getMetodoPagamento(), pedido);
        pedido.setValorPago(valorFinal);
        
        pagamento.setRealizado(true);
    }
}
