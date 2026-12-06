package com.cafeteria.aplicacao.promocoes.port;

import com.cafeteria.promocoes.domain.model.Cupom;

import java.util.List;
import java.util.Optional;

public interface CupomRepository {
    List<Cupom> listar();
    Optional<Cupom> buscarPorId(Long id);
    Optional<Cupom> buscarPorCodigo(String codigo);
    Cupom salvar(Cupom cupom);
}
