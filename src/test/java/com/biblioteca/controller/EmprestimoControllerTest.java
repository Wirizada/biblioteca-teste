package com.biblioteca.controller;

import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Livro;
import com.biblioteca.model.Membro;
import com.biblioteca.model.enums.Status;
import com.biblioteca.repository.LivroRepositoryEmMemoria;
import com.biblioteca.repository.MembroRepositoryEmMemoria;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EmprestimoControllerTest {

    @TestConfiguration
    static class ClockTest {
        @Bean
        @Primary
        Clock relogioParado() {
            return Clock.fixed(Instant.parse("2026-11-12T10:00:00Z"), ZoneOffset.UTC);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LivroRepositoryEmMemoria livroRepositoryEmMemoria;

    @Autowired
    private MembroRepositoryEmMemoria membroRepositoryEmMemoria;

    @Test
    void membroInexistenteDa404() throws Exception {
        UUID id = UUID.randomUUID();
        Livro livroTeste = new Livro(id, "Teste", Status.DISPONIVEL, "Teste");

        livroRepositoryEmMemoria.salvar(livroTeste);

        mockMvc.perform(post("/emprestimos").contentType("application/json")
                        .content("{\"livroId\":\"" + livroTeste.getId() + "\"}"))
                .andExpect(status().isNotFound())
                .andExpect(status().reason("Membro inexistente"));
    }

    @Test
    void livroInexistenteDa404() throws Exception {
        UUID id = UUID.randomUUID();
        Membro membroTeste = new Membro(id, "João", "12345678901");

        membroRepositoryEmMemoria.salvar(membroTeste);

        mockMvc.perform(post("/emprestimos").contentType("application/json")
                        .content("{\"membroId\":\"" + membroTeste.getId() + "\"}"))
                .andExpect(status().isNotFound())
                .andExpect(status().reason("Livro inexistente"));
    }

    @Test
    void realizarEmprestimo() throws Exception {
        UUID id = UUID.randomUUID();
        Membro membroTeste = new Membro(id, "João", "12345678901");
        Livro livroTeste = new Livro(id, "Teste", Status.DISPONIVEL, "Teste");

        livroRepositoryEmMemoria.salvar(livroTeste);
        membroRepositoryEmMemoria.salvar(membroTeste);

        mockMvc.perform(post("/emprestimos").contentType("application/json")
                        .content("{\"membroId\":\"" + membroTeste.getId() + "\",\"livroId\":\"" +
                                livroTeste.getId() + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.emprestimoId").exists())
                .andExpect(jsonPath("$.dataDevolucao").value("2026-11-26"));
    }

    @Test
    void naoRealizarEmprestimoDeLivroEmprestado() throws Exception {
        UUID id = UUID.randomUUID();
        Membro membroTeste = new Membro(id, "João", "12345678901");
        Livro livroTeste = new Livro(id, "Teste", Status.EMPRESTADO, "Teste");

        livroRepositoryEmMemoria.salvar(livroTeste);
        membroRepositoryEmMemoria.salvar(membroTeste);

        mockMvc.perform(post("/emprestimos").contentType("application/json")
                        .content("{\"membroId\":\"" + membroTeste.getId() + "\",\"livroId\":\"" +
                                livroTeste.getId() + "\"}"))
                .andExpect(status().isConflict())
                .andExpect(status().reason("Livro não está disponivel para emprestimo."));
    }

    @Test
    void naoRealizarMaisDeTresEmprestimoPorMembro() throws Exception {
        UUID id = UUID.randomUUID();
        Membro membroTeste = new Membro(id, "João", "12345678901");
        Livro livroTeste = new Livro(id, "Teste", Status.DISPONIVEL, "Teste");
        LocalDate hoje = LocalDate.of(2026, 11, 12);

        livroRepositoryEmMemoria.salvar(livroTeste);
        membroRepositoryEmMemoria.salvar(membroTeste);

        for (int i = 0; i < 3; i++) {
            Livro livro = new Livro(UUID.randomUUID(), "Livro Teste", Status.DISPONIVEL, "Autor Teste");
            Emprestimo.criarEmprestimo(livro, membroTeste, hoje);
        }

        mockMvc.perform(post("/emprestimos").contentType("application/json")
                        .content("{\"membroId\":\"" + membroTeste.getId() + "\",\"livroId\":\"" +
                                livroTeste.getId() + "\"}"))
                .andExpect(status().isConflict())
                .andExpect(status().reason("Membro não tem vaga para realizar emprestimo."));
    }
}
