package com.ufcg.psoft.commerce.service.estabelecimento;

public interface EstabelecimentoValidacaoService {

    void validarExistenciaEstabelecimento(Long id);

    void validarEstabelecimentoAutenticado(Long id, String codigoAcesso);
}
