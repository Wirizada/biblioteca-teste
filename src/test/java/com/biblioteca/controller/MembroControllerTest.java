package com.biblioteca.controller;

import com.biblioteca.model.Membro;
import com.biblioteca.repository.MembroRepositoryEmMemoria;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
class MembroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MembroRepositoryEmMemoria membroRepository;

    @Test
    void membroInexistenteRetorna404() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(get("/membros/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void membroExistenteRetorna200() throws Exception {
        UUID id = UUID.randomUUID();
        Membro membroTeste = new Membro(id, "Gabriel Souza", "12345678900");

        membroRepository.salvar(membroTeste);

        mockMvc.perform(get("/membros/{id}", id))
                .andExpect(jsonPath("$.nome").value("Gabriel Souza"))
                .andExpect(jsonPath("$.cpf").doesNotExist())
                .andExpect(status().isOk());
    }

    @Test
    void naoCriaMembroComCpfVazioRetorna400() throws Exception {
        mockMvc.perform(post("/membros")
                        .contentType("application/json")
                        .content("""
                        {"nome": "Gabriel Vaz", "cpf": " "}
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void criarMembroComSucessoRetorna201() throws Exception {
        mockMvc.perform(post("/membros")
                        .contentType("application/json")
                        .content("""
                        {"nome": "Gabriel Vaz", "cpf": "12345678911"}
                        """))
                .andExpect(jsonPath("$.nome").value("Gabriel Vaz"))
                .andExpect(jsonPath("$.cpf").doesNotExist())
                .andExpect(status().isCreated());
    }

    @Test
    void naoCriarMembroComOMesmoCPF() throws Exception {
        membroRepository.salvar(new Membro(UUID.randomUUID(), "João Costa", "12345678901"));

        mockMvc.perform(post("/membros")
                        .contentType("application/json")
                        .content("""
                                {"nome": "Gabriel Vaz", "cpf": "12345678901"}
                                """))
                .andExpect(status().isConflict());
    }

}