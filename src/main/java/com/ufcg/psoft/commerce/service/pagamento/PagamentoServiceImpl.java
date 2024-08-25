package com.ufcg.psoft.commerce.service.pagamento;

import com.ufcg.psoft.commerce.dto.pagamento.PagamentoResponseDTO;
import com.ufcg.psoft.commerce.model.Pagamento;
import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;
import com.ufcg.psoft.commerce.repository.PagamentoRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.util.HashMap;

@Service
public class PagamentoServiceImpl implements PagamentoService {

    @Autowired
    HashMap<MetodoPagamentoEnum, MetodoPagamento> metodosPagamento;
    @Bean
    public HashMap<MetodoPagamentoEnum, MetodoPagamento> metodosPagamentoHashMap() {
        HashMap<MetodoPagamentoEnum, MetodoPagamento> metodosPagamento = new HashMap<>();

        metodosPagamento.put(MetodoPagamentoEnum.CREDITO, new MetodoPagamentoCredito());
        metodosPagamento.put(MetodoPagamentoEnum.DEBITO, new MetodoPagamentoDebito());
        metodosPagamento.put(MetodoPagamentoEnum.PIX, new MetodoPagamentoPix());

        return metodosPagamento;
    }

    @Autowired
    PagamentoRepository pagamentoRepository;

    @Autowired
    ModelMapper modelMapper;

    MetodoPagamento metodoPagamento;

    @Override
    public PagamentoResponseDTO criarPagamento(MetodoPagamentoEnum metodoPagamentoEnum, double valor) {
        metodoPagamento = metodosPagamento.get(metodoPagamentoEnum);

        Pagamento pagamento = Pagamento.builder()
                .metodoPagamento(metodoPagamentoEnum)
                .build();

        pagamentoRepository.save(pagamento);

        return modelMapper.map(pagamento, PagamentoResponseDTO.class);
    }

    @Override
    public void mudarMetodoPagamento(MetodoPagamentoEnum metodoPagamentoEnum) {
        metodoPagamento = metodosPagamento.get(metodoPagamentoEnum);
    }

    @Override
    public double getValorFinal(double valor) {
        return metodoPagamento.getDesconto(valor);
    }
}
