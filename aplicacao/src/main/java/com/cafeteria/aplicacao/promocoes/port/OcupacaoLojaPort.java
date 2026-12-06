package com.cafeteria.aplicacao.promocoes.port;

public interface OcupacaoLojaPort {
    int contarComandasAbertas();
    int capacidadeDeComandas();
    void atualizarComandasAbertas(int quantidade);
    void atualizarCapacidadeDeComandas(int capacidade);
}
