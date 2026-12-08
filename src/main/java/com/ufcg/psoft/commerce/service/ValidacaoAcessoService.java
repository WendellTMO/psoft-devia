package com.ufcg.psoft.commerce.service;

import java.util.function.Function;
import java.util.function.Supplier;

import org.springframework.data.repository.CrudRepository;

import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;

/**
 * Centraliza a regra de buscar um usuário pelo id e conferir o seu código de acesso.
 * Cada serviço de validação informa o repositório, como obter o código de acesso
 * e qual exceção lançar quando o usuário não existe.
 */
public abstract class ValidacaoAcessoService<T> {

    private final CrudRepository<T, Long> repositorio;
    private final Function<T, String> obterCodigoAcesso;
    private final Supplier<? extends RuntimeException> usuarioNaoEncontrado;

    protected ValidacaoAcessoService(
            CrudRepository<T, Long> repositorio,
            Function<T, String> obterCodigoAcesso,
            Supplier<? extends RuntimeException> usuarioNaoEncontrado) {
        this.repositorio = repositorio;
        this.obterCodigoAcesso = obterCodigoAcesso;
        this.usuarioNaoEncontrado = usuarioNaoEncontrado;
    }

    public void validarExistencia(Long id) {
        if (!repositorio.existsById(id)) {
            throw usuarioNaoEncontrado.get();
        }
    }

    public void validarAutenticado(Long id, String codigoAcesso) {
        recuperarAutenticado(id, codigoAcesso);
    }

    public T recuperarAutenticado(Long id, String codigoAcesso) {
        T usuario = repositorio.findById(id)
                .orElseThrow(usuarioNaoEncontrado);

        if (!obterCodigoAcesso.apply(usuario).equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return usuario;
    }
}
