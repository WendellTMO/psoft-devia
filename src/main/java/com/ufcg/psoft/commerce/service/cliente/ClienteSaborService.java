package com.ufcg.psoft.commerce.service.cliente;

import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;
import java.util.Optional;
import java.util.List;

public interface ClienteSaborService {

    SaborResponseDTO demonstrarInteresseSabor(Long id, Long saborId, String codigoAcesso);

    List<SaborResponseDTO> visualizarCardapio(Long idEstabelecimento, Optional<TipoSaborEnum> tipo);

    List<SaborResponseDTO> visualizarInteressesSabor(Long id, String codigoAcesso);
}
