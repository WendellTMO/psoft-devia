package com.ufcg.psoft.commerce.repository;

import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SaborRepository extends JpaRepository<Sabor, Long> {
    List<Sabor> findAllByEstabelecimentoId(Long estabelecimentoId);

    List<Sabor> findAllByEstabelecimentoIdOrderByDisponivelDesc(Long estabelecimentoId);

    List<Sabor> findAllByEstabelecimentoIdAndTipoOrderByDisponivelDesc(Long estabelecimentoId, TipoSaborEnum tipoSabor);

    List<Sabor> findAllByClientesInteressadosId(Long clienteId); 

    Optional<Sabor> findByIdAndEstabelecimentoId(Long saborId, Long EstabelecimentoId);

    void deleteAllByEstabelecimentoId(Long estabelecimentoId);

    boolean existsByIdAndEstabelecimentoId(Long id, Long estabelecimentoId);
}
