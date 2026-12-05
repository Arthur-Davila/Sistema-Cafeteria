package com.cafeteria.infraestrutura.acesso.persistence;

import com.cafeteria.acesso.domain.model.Funcionario;
import com.cafeteria.acesso.domain.model.Matricula;
import com.cafeteria.acesso.domain.model.PerfilAcesso;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "funcionarios")
public class FuncionarioEntity {

    @Id
    @Column(name = "matricula", nullable = false, length = 20)
    private String matricula;

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(name = "perfil", nullable = false, length = 20)
    private PerfilAcesso perfil;

    @Column(name = "senha_hash", nullable = false, length = 100)
    private String senhaHash;

    @Column(name = "ativo", nullable = false)
    private boolean ativo;

    protected FuncionarioEntity() {
    }

    static FuncionarioEntity de(Funcionario funcionario) {
        FuncionarioEntity entidade = new FuncionarioEntity();
        entidade.matricula = funcionario.getMatricula().valor();
        entidade.atualizar(funcionario);
        return entidade;
    }

    void atualizar(Funcionario funcionario) {
        this.nome = funcionario.getNome();
        this.perfil = funcionario.getPerfil();
        this.senhaHash = funcionario.getSenhaCodificada();
        this.ativo = funcionario.isAtivo();
    }

    Funcionario paraDominio() {
        return Funcionario.restaurar(new Matricula(matricula), nome, perfil, senhaHash, ativo);
    }
}
