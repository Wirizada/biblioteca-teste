package com.biblioteca.model;

import com.biblioteca.model.enums.Status;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Membro {

    private UUID id;
    private String nome;
    private String cpf;
    private List<Emprestimo> livrosEmprestados = new ArrayList<>();
    private static final int LIMITE = 3;

    public Membro(UUID id, String nome, String cpf) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public List<Emprestimo> getLivrosEmprestados() {
        return List.copyOf(livrosEmprestados);
    }

    public void registrarEmprestimo(Emprestimo emprestimo) {
        if (!temVaga()) {
            throw new IllegalStateException("Membro não tem limite disponivel");
        }

        livrosEmprestados.add(emprestimo);
    }

    public static Membro criarMembro(String nome, String cpf) {
        return new Membro(UUID.randomUUID(), nome, cpf);
    }

    public boolean temVaga() {
        return livrosEmprestados.size() < LIMITE;
    }
}
