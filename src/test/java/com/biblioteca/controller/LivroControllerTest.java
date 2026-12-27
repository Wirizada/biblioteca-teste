package com.biblioteca.controller;

import com.biblioteca.model.Livro;
import com.biblioteca.model.enums.Status;
import com.biblioteca.repository.LivroRepositoryEmMemoria;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class LivroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LivroRepositoryEmMemoria livroRepositoryEmMemoria;

    @Test
    void livroInexistenteRetorna404() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(get("/livros/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void livroExistenteRetorna200() throws Exception {
        UUID id = UUID.randomUUID();
        Livro livroTeste = new Livro(id, "Piracanjuba", Status.DISPONIVEL, "Assis");

        livroRepositoryEmMemoria.salvar(livroTeste);

        mockMvc.perform(get("/livros/{id}", id))
                .andExpect(jsonPath("$.status").value("DISPONIVEL"))
                .andExpect(jsonPath("$.titulo").value("Piracanjuba"))
                .andExpect(jsonPath("$.autor").value("Assis"))
                .andExpect(status().isOk());
    }

    @Test
    void naoCriaLivroComAutorVazioRetorna400() throws Exception {
        mockMvc.perform(post("/livros")
                        .contentType("application/json")
                        .content("""
                        {"titulo": "Piracanjuba", "autor": " "}
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void criarLivroComSucessoRetorna201() throws Exception {
        mockMvc.perform(post("/livros")
                        .contentType("application/json")
                        .content("""
                        {"titulo": "Iracema", "autor": "Jose de Alencar"}
                        """))
                .andExpect(jsonPath("$.titulo").value("Iracema"))
                .andExpect(jsonPath("$.autor").value("Jose de Alencar"))
                .andExpect(status().isCreated());
    }
}