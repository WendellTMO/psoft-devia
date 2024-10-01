package com.ufcg.psoft.commerce.repository;

import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.model.enums.EntregadorStatusEnum;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssociacaoRepository extends JpaRepository<Associacao, Long> {
    List<Associacao> findByEstabelecimentoId(Long estabelecimentoId);

    Optional<Associacao> findByEstabelecimentoIdAndEntregadorId(Long estabelecimentoId, Long entregadorId);

    List<Associacao> findByEstabelecimentoIdAndAssociacaoStatus(Long estabelecimentoId, AssociacaoStatusEnum associacaoStatus);

    List<Associacao> findByEntregadorId(Long entregadorId);

    List<Associacao> findByEntregadorIdAndAssociacaoStatus(Long entregadorId, AssociacaoStatusEnum associacaoStatus);

    boolean existsByEstabelecimentoIdAndEntregadorId(Long estabelecimentoId, Long entregadorId);

    void deleteAllByEstabelecimentoId(Long estabelecimentoId);

    List<Associacao> findByEstabelecimentoIdAndEntregadorStatus(Long estabelecimentoId, EntregadorStatusEnum status);
}
