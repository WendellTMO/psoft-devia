package com.ufcg.psoft.commerce.repository;

import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

import java.util.Set;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SaborRepository extends JpaRepository<Sabor, Long> {
    Set<Sabor> findAllByEstabelecimentoId(Long estabelecimentoId);

    Set<Sabor> findByEstabelecimentoIdOrderByDisponivelDesc(Long estabelecimentoId);

    Set<Sabor> findAllByEstabelecimentoIdAndTipoOrderByDisponivelDesc(Long estabelecimentoId, TipoSaborEnum tipoSabor);

    Optional<Sabor> findByIdAndEstabelecimentoId(Long saborId, Long EstabelecimentoId);

    void deleteByEstabelecimentoId(Long estabelecimentoId);

    boolean existsByIdAndEstabelecimentoId(Long id, Long estabelecimentoId);
}
