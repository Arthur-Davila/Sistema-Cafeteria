package com.cafeteria.infraestrutura.promocoes;

import com.cafeteria.aplicacao.promocoes.port.OcupacaoLojaPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class OcupacaoLojaAdapter implements OcupacaoLojaPort {
    private final AtomicInteger comandasAbertas = new AtomicInteger();
    private final AtomicInteger capacidade;

    public OcupacaoLojaAdapter(@Value("${cafeteria.loja.capacidade-comandas:20}") int capacidade) {
        this.capacidade = new AtomicInteger(capacidade);
    }

    @Override public int contarComandasAbertas() { return comandasAbertas.get(); }
    @Override public int capacidadeDeComandas() { return capacidade.get(); }
    @Override public void atualizarComandasAbertas(int quantidade) {
        if (quantidade < 0) throw new IllegalArgumentException("comandasAbertas nao pode ser negativa");
        comandasAbertas.set(quantidade);
    }
    @Override public void atualizarCapacidadeDeComandas(int capacidadeLoja) {
        if (capacidadeLoja <= 0) throw new IllegalArgumentException("capacidade deve ser maior que zero");
        capacidade.set(capacidadeLoja);
    }
}
