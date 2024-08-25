package com.ufcg.psoft.commerce.repository;

import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

import java.util.Set;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SaborRepository extends JpaRepository<Sabor, Long> {
    Set<Sabor> findAllByEstabelecimentoId(Long estabelecimentoId);

    Set<Sabor> findAllByEstabelecimentoIdAndDisponivel(Long estabelecimentoId, boolean disponivel);

    Set<Sabor> findAllByEstabelecimentoIdAndTipo(Long estabelecimentoId, TipoSaborEnum tipoSabor);

    Optional<Sabor> findByIdAndEstabelecimentoId(Long saborId, Long EstabelecimentoId);

    Set<Sabor> findAllByEstabelecimentoIdAndDisponivel(Long estabelecimentoId, Boolean disponivel);

    void deleteByEstabelecimentoId(Long estabelecimentoId);
}
