package com.ufcg.psoft.commerce.service.sabor;

import com.ufcg.psoft.commerce.repository.SaborRepository;

import jakarta.transaction.Transactional;

import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.SaborNotificacaoDisponivel;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;
import com.ufcg.psoft.commerce.dto.sabor.SaborEventNotificacaoDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.exception.SaborNaoExisteException;
import com.ufcg.psoft.commerce.exception.SaborDisponivelException;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SaborServiceImpl implements SaborService {
    @Autowired
    private SaborRepository repository;

    @Autowired
    ModelMapper modelMapper;

    @Override
    @Transactional
    public SaborResponseDTO alterar(Long id, SaborPutRequestDTO saborPostPutDTO) {
        Sabor sabor = repository.findById(id).orElseThrow(SaborNaoExisteException::new);
        Boolean statusAnteriorSabor = sabor.isDisponivel();
        
        modelMapper.map(saborPostPutDTO, sabor);

        if(statusAnteriorSabor == false && sabor.isDisponivel()){
            notificarClientesInteressados(sabor);
        }
        
        return modelMapper.map(repository.save(sabor), SaborResponseDTO.class);
    }

    @Transactional
    private void notificarClientesInteressados(Sabor sabor){
        for(SaborNotificacaoDisponivel evento : sabor.getListenerNotificacaoDisponivel()){
            evento.notificar();
        }
        sabor.setListenerNotificacaoDisponivel(new ArrayList<>());
    }

    @Override 
    public void remover(Long id) {
        Sabor sabor = repository.findById(id).orElseThrow(SaborNaoExisteException::new);

        repository.delete(sabor);
    }

    @Override
    public List<SaborResponseDTO> recuperar(Long estabelecimentoId, TipoSaborEnum tipoSabor) {
        return repository.findAllByEstabelecimentoIdAndTipoOrderByDisponivelDesc(estabelecimentoId, tipoSabor)
                        .stream()
                        .map(SaborResponseDTO::new)
                        .collect(Collectors.toList());
    }

    @Override
    public List<SaborResponseDTO> recuperar(Long estabelecimentoId) {

        return repository.findByEstabelecimentoIdOrderByDisponivelDesc(estabelecimentoId)
                        .stream()
                        .map(SaborResponseDTO::new)
                        .collect(Collectors.toList());
    }

    @Override
    public SaborResponseDTO recuperar(Long saborId, Long estabelecimentoId) {
        Sabor sabor = repository.findByIdAndEstabelecimentoId(saborId, estabelecimentoId)
                .orElseThrow(SaborNaoExisteException::new);

        return modelMapper.map(sabor, SaborResponseDTO.class);
    }

    @Override
    public SaborResponseDTO criar(Estabelecimento estabelecimento, SaborPostRequestDTO saborPostRequestDTO) {
        Sabor sabor = new Sabor();
        modelMapper.map(saborPostRequestDTO, sabor);
        sabor.setEstabelecimento(estabelecimento);
        repository.save(sabor);
        return new SaborResponseDTO(sabor);
        
    }

    @Override
    public void removerPorEstabelecimento(Long id) {
        repository.deleteByEstabelecimentoId(id);
    }

    @Override
    @Transactional
    public void inscreverClienteInteressado(Long id, Cliente cliente){
        Sabor sabor = repository.findById(id)
            .orElseThrow(SaborNaoExisteException::new);

        if(sabor.isDisponivel()){
            throw new SaborDisponivelException();
        }

        String mensagem = "[Notificacao enviada para cliente '" + cliente.getNome() + "' (id: " + cliente.getId() + ")]" 
            +": O sabor '" + sabor.getNome() + "'' esta disponivel no estabelecimento '" +sabor.getEstabelecimento().getId()+ "'!";

        SaborEventNotificacaoDTO eventoDTO = SaborEventNotificacaoDTO.builder().mensagem(mensagem).build();
        SaborNotificacaoDisponivel evento = SaborNotificacaoDisponivel.builder().evento(eventoDTO).build();

        sabor.getListenerNotificacaoDisponivel().add(evento);
    }
}
