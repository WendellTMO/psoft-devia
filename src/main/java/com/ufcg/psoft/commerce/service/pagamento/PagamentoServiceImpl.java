package com.ufcg.psoft.commerce.service.pagamento;

import com.ufcg.psoft.commerce.factory.MetodoPagamentoFactory;
import com.ufcg.psoft.commerce.model.MetodoPagamento;
import com.ufcg.psoft.commerce.model.Pagamento;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;
import com.ufcg.psoft.commerce.repository.PagamentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PagamentoServiceImpl implements PagamentoService {

    @Autowired
    PagamentoRepository pagamentoRepository;

    @Override
    public double calcularValorFinal(Pedido pedido) {
        MetodoPagamentoEnum metodoPagamentoEnum = pedido.getPagamento().getMetodoPagamento();

        MetodoPagamento metodoPagamento = MetodoPagamentoFactory.getMetodoPagamento(metodoPagamentoEnum);
        double valorTotal = pedido.getValorTotal();
        return metodoPagamento.getDesconto(valorTotal);
    }

    @Override
    public void pagar(Pedido pedido) {
        Pagamento pagamento = pedido.getPagamento();        
        pagamento.setRealizado(true);
    }
}
