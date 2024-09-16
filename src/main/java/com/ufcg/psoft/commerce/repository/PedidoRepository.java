package com.ufcg.psoft.commerce.repository;

import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    void deleteAllByEstabelecimentoId(Long estabelecimentoId);
    void deleteAllByClienteId(Long clienteId);
    Optional<Pedido> findByIdAndClienteId(Long id, Long clienteId);
    List<Pedido> findAllByClienteIdAndStatusOrderByDataPedidoDesc(Long clienteId, PedidoStatusEnum status);
    List<Pedido> findAllByClienteId(Long clienteId);
}
