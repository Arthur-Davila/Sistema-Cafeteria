package com.cafeteria.aplicacao.promocoes.port;

import com.cafeteria.promocoes.domain.model.CupomUso;

public interface CupomUsoRepository {
    boolean existeUso(Long cupomId, String cpf);
    CupomUso salvar(CupomUso uso);
}
