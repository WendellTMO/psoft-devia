package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.model.Estabelecimento;

public interface EstabelecimentoValidacaoService {

    void validarExistenciaEstabelecimento(Long id);

    void validarEstabelecimentoAutenticado(Long id, String codigoAcesso);

    Estabelecimento recuperarEstabelecimentoValidado(Long id, String codigoAcesso);
}
