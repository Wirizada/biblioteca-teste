package com.biblioteca.service;

import com.biblioteca.exception.LivroNaoEncontradoException;
import com.biblioteca.exception.MembroNaoEncontradoException;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Livro;
import com.biblioteca.model.Membro;
import com.biblioteca.model.enums.Status;

import com.biblioteca.repository.LivroRepositoryEmMemoria;

import com.biblioteca.repository.MembroRepositoryEmMemoria;
import org.junit.jupiter.api.Test;


import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EmprestimoServiceTest {

    @Test
    void livroInexistenteLancaAviso() {

        MembroRepositoryEmMemoria membroRepositoryEmMemoria = new MembroRepositoryEmMemoria();

        UUID id = UUID.randomUUID();
        Membro membroTeste = new Membro(id, "João", "12345678901");

        membroRepositoryEmMemoria.salvar(membroTeste);

        EmprestimoService service = new EmprestimoService(new LivroRepositoryEmMemoria(), membroRepositoryEmMemoria,
                Clock.fixed(Instant.parse("2026-11-12T10:00:00Z"), ZoneOffset.UTC));

        assertThrows(LivroNaoEncontradoException.class, () -> service.realizarEmprestimo(UUID.randomUUID(), membroTeste.getId()));
    }

    @Test
    void membroInexistenteLancaAviso() {

        LivroRepositoryEmMemoria livroRepositoryEmMemoria = new LivroRepositoryEmMemoria();

        UUID id = UUID.randomUUID();
        Livro livroTeste = new Livro(id, "Teste", Status.DISPONIVEL, "Teste");

        livroRepositoryEmMemoria.salvar(livroTeste);

        EmprestimoService service = new EmprestimoService(livroRepositoryEmMemoria,
                new MembroRepositoryEmMemoria(), Clock.fixed(Instant.parse("2026-11-12T10:00:00Z"), ZoneOffset.UTC));

        assertThrows(MembroNaoEncontradoException.class, () -> service.realizarEmprestimo(livroTeste.getId(), UUID.randomUUID()));
    }

    @Test
    void realizaEmprestimoComDataDeDevolucaoCorreta() {
        LivroRepositoryEmMemoria livroRepositoryEmMemoria = new LivroRepositoryEmMemoria();
        MembroRepositoryEmMemoria membroRepositoryEmMemoria = new MembroRepositoryEmMemoria();
        UUID livroId = UUID.randomUUID();
        UUID membroId = UUID.randomUUID();

        Livro livroTeste = new Livro(livroId, "Teste", Status.DISPONIVEL, "Teste");
        Membro membroTeste = new Membro(membroId, "João", "12345678901");

        membroRepositoryEmMemoria.salvar(membroTeste);
        livroRepositoryEmMemoria.salvar(livroTeste);

        EmprestimoService service = new EmprestimoService(livroRepositoryEmMemoria,
                membroRepositoryEmMemoria, Clock.fixed(Instant.parse("2026-11-12T10:00:00Z"), ZoneOffset.UTC));

        Emprestimo emprestimo = service.realizarEmprestimo(livroTeste.getId(), membroTeste.getId());
        assertEquals(LocalDate.of(2026, 11, 26), emprestimo.getDataDevolucao());
    }

}