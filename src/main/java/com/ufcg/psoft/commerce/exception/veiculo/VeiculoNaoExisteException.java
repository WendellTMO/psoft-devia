package com.ufcg.psoft.commerce.exception.veiculo;

import com.ufcg.psoft.commerce.exception.CommerceException;

public class VeiculoNaoExisteException extends CommerceException {
    public VeiculoNaoExisteException() {
        super("O veiculo consultado nao existe!");
    }
}
