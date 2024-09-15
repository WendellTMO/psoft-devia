package com.ufcg.psoft.commerce.repository;

import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssociacaoRepository extends JpaRepository<Associacao, Long> {
    List<Associacao> findByEstabelecimentoId(Long estabelecimentoId);

    List<Associacao> findByEstabelecimentoIdAndStatus(Long estabelecimentoId, AssociacaoStatusEnum Status);

    List<Associacao> findByEntregadorId(Long entregadorId);

    List<Associacao> findByEntregadorIdAndStatus(Long entregadorId, AssociacaoStatusEnum Status);

    boolean existsByEstabelecimentoIdAndEntregadorId(Long estabelecimentoId, Long entregadorId);

    void deleteAllByEstabelecimentoId(Long estabelecimentoId);
}
