package com.ufcg.psoft.commerce.service.estabelecimento;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoDetailResponseDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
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
    private ModelMapper modelMapper;

    @Autowired
    private EstabelecimentoValidacaoService estabelecimentoValidacaoService;

    @Autowired
    private AssociacaoService associacaoService;

    @Autowired
    private SaborService saborService;

    @Autowired
    private PedidoService pedidoService;

    @Override
    public EstabelecimentoDetailResponseDTO alterar(Long id,
            EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
        estabelecimentoValidacaoService.validarExistenciaEstabelecimento(id);

        Estabelecimento estabelecimento = modelMapper.map(estabelecimentoPostPutRequestDTO, Estabelecimento.class);

        return modelMapper.map(estabelecimentoRepository.save(estabelecimento), EstabelecimentoDetailResponseDTO.class);
    }

    @Override
    public EstabelecimentoDetailResponseDTO criar(EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
        Estabelecimento estabelecimento = modelMapper.map(estabelecimentoPostPutRequestDTO, Estabelecimento.class);

        return modelMapper.map(estabelecimentoRepository.save(estabelecimento), EstabelecimentoDetailResponseDTO.class);
    }

    @Override
    @Transactional
    public void remover(Long id) {
        estabelecimentoValidacaoService.validarExistenciaEstabelecimento(id);

        associacaoService.remover(id);

        pedidoService.removerTodosPorEstabelecimento(id);

        estabelecimentoRepository.deleteById(id);
    }

    @Override
    public List<EstabelecimentoDetailResponseDTO> listar() {
        List<Estabelecimento> estabelecimentos = estabelecimentoRepository.findAll();

        return estabelecimentos.stream()
                .map(EstabelecimentoDetailResponseDTO::new)
                .toList();
    }

    @Override
    public EstabelecimentoDetailResponseDTO recuperar(Long id) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        return modelMapper.map(estabelecimentoRepository.save(estabelecimento), EstabelecimentoDetailResponseDTO.class);
    }

}
