package com.biblioteca.service;

import com.biblioteca.exception.LivroNaoEncontradoException;
import com.biblioteca.repository.LivroRepositoryEmMemoria;
import com.biblioteca.repository.MembroRepositoryEmMemoria;
import org.junit.jupiter.api.Test;


import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EmprestimoServiceTest {

    @Test
    void livroInexistenteLancaAviso() {
        EmprestimoService service = new EmprestimoService(new LivroRepositoryEmMemoria(),
                new MembroRepositoryEmMemoria(),
                Clock.fixed(Instant.parse("2026-11-12T10:00:00Z"), ZoneOffset.UTC));

        assertThrows(LivroNaoEncontradoException.class, () -> service.realizarEmprestimo(UUID.randomUUID(), UUID.randomUUID()));
    }
}