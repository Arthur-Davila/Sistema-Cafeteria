package com.cafeteria.aplicacao.pedido;

import com.cafeteria.aplicacao.compartilhado.RecursoNaoEncontradoException;
import com.cafeteria.aplicacao.testes.Cenario;
import com.cafeteria.compartilhado.domain.ProdutoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;
import com.cafeteria.pedido.domain.model.SetorDeProducao;
import com.cafeteria.pedido.domain.model.SetorId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** F04.4: cadastro de setores produtivos e do vínculo produto → setor. */
class SetorServicoTest {

    final Cenario c = new Cenario();

    @Test
    void nomeDeSetorNaoPodeSeRepetirNemIgnorandoMaiusculas() {
        c.setorServico.cadastrar("Confeitaria");
        assertThrows(RegraDeNegocioException.class, () -> c.setorServico.cadastrar("confeitaria"));
        assertThrows(RegraDeNegocioException.class, () -> c.setorServico.cadastrar("BAR"));
    }

    @Test
    void renomearParaONomeDeOutroSetorEhRecusadoMasParaOProprioNomeNao() {
        SetorDeProducao confeitaria = c.setorServico.cadastrar("Confeitaria");
        assertThrows(RegraDeNegocioException.class, () -> c.setorServico.renomear(confeitaria.id(), "Cozinha"));
        assertEquals("Confeitaria", c.setorServico.renomear(confeitaria.id(), "Confeitaria").nome());
        assertEquals("Doces", c.setorServico.renomear(confeitaria.id(), "Doces").nome());
    }

    @Test
    void produtoPodeTrocarDeSetorEFicaSempreComUmSo() {
        SetorDeProducao confeitaria = c.setorServico.cadastrar("Confeitaria");
        c.setorServico.vincularProduto(c.croissant.id(), confeitaria.id());

        assertEquals(confeitaria.id(), c.setorServico.setorDoProduto(c.croissant.id()).orElseThrow().id());
        assertEquals(confeitaria.id(), c.setorServico.vinculos().get(c.croissant.id()));
    }

    @Test
    void naoVinculaProdutoASetorInativoNemInexistente() {
        SetorDeProducao confeitaria = c.setorServico.cadastrar("Confeitaria");
        c.setorServico.desativar(confeitaria.id());

        assertThrows(RegraDeNegocioException.class,
                () -> c.setorServico.vincularProduto(c.croissant.id(), confeitaria.id()));
        assertThrows(RecursoNaoEncontradoException.class,
                () -> c.setorServico.vincularProduto(c.croissant.id(), SetorId.novo()));
    }

    @Test
    void produtoSemVinculoNaoTemSetor() {
        assertTrue(c.setorServico.setorDoProduto(ProdutoId.novo()).isEmpty());
    }

    @Test
    void estacaoSoPodeSerCadastradaEmSetorExistente() {
        assertThrows(RecursoNaoEncontradoException.class, () -> c.estacaoServico.cadastrar("Forno", SetorId.novo()));
    }

    @Test
    void nomesPorIdTraduzIdsEmNomes() {
        assertEquals("Bar", c.setorServico.nomesPorId().get(c.setorBar.id()));
        assertFalse(c.setorServico.nomesPorId().containsKey(SetorId.novo()));
    }
}
