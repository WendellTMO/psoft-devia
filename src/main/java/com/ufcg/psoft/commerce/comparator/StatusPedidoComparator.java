package com.ufcg.psoft.commerce.comparator;

import java.util.Comparator;

import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;

public class StatusPedidoComparator implements Comparator<Pedido> {

    @Override
    public int compare(Pedido pedido, Pedido outroPedido) {
        PedidoStatusEnum status = pedido.getStatus();
        PedidoStatusEnum outroStatus = outroPedido.getStatus();
    
        if(status == outroStatus)
            return 0; // If statuses are the same, do nothing
        
        if(status == PedidoStatusEnum.ENTREGUE)
            return -1; // If only pedido is ENTREGUE, pedido comes first
        else if(outroStatus == PedidoStatusEnum.ENTREGUE)
            return 1; // If only outroPedido is ENTREGUE, outroPedido comes first
        else
            return 0; // For all non-mentioned cases, do nothing
    }

}
