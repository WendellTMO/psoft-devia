package com.ufcg.psoft.commerce.service.estabelecimento;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoDetailResponseDTO;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.associacao.AssociacaoService;
import com.ufcg.psoft.commerce.service.pedido.PedidoService;
import com.ufcg.psoft.commerce.service.sabor.SaborService;

import jakarta.transaction.Transactional;

@Service
public class EstabelecimentoCRUDServiceImpl implements EstabelecimentoCRUDService {

    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private AssociacaoService associacaoService;

    @Autowired
    private SaborService saborService;

    @Autowired
    private PedidoService pedidoService;

    @Override
    public EstabelecimentoDetailResponseDTO alterar(Long id, String codigoAcesso,
            EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso))
            throw new CodigoDeAcessoInvalidoException();

        modelMapper.map(estabelecimentoPostPutRequestDTO, estabelecimento);
        estabelecimentoRepository.save(estabelecimento);

        return new EstabelecimentoDetailResponseDTO(estabelecimento, saborService.recuperar(estabelecimento.getId()));
    }

    @Override
    public EstabelecimentoDetailResponseDTO criar(EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
        Estabelecimento estabelecimento = modelMapper.map(estabelecimentoPostPutRequestDTO, Estabelecimento.class);

        estabelecimento = estabelecimentoRepository.save(estabelecimento);

        return new EstabelecimentoDetailResponseDTO(estabelecimento, saborService.recuperar(estabelecimento.getId()));
    }

    @Override
    @Transactional
    public void remover(Long id, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        saborService.removerPorEstabelecimento(estabelecimento.getId());

        associacaoService.remover(estabelecimento.getId());

        pedidoService.removerTodosPorEstabelecimento(id);
        
        estabelecimentoRepository.delete(estabelecimento);
    }

    @Override
    public List<EstabelecimentoDetailResponseDTO> listar() {
        List<Estabelecimento> estabelecimentos = estabelecimentoRepository.findAll();

        List<EstabelecimentoDetailResponseDTO> estabelecimentosDTO = estabelecimentos.stream()
                .map(estabelecimento -> new EstabelecimentoDetailResponseDTO(estabelecimento,
                        saborService.recuperar(estabelecimento.getId())))
                .toList();
        return estabelecimentosDTO;
    }

    @Override
    public EstabelecimentoDetailResponseDTO recuperar(Long id) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        return new EstabelecimentoDetailResponseDTO(estabelecimento, saborService.recuperar(id));
    }

}
