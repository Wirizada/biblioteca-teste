package com.biblioteca.controller;

import com.biblioteca.controller.dto.EmprestimoRequestDTO;
import com.biblioteca.controller.dto.EmprestimoResponseDTO;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Livro;
import com.biblioteca.model.Membro;
import com.biblioteca.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDate;

@RestController
public class EmprestimoController {

    private final LivroRepository livroRepository;

    private final MembroRepository membroRepository;

    private final Clock clock;

    public EmprestimoController(LivroRepository livroRepository, MembroRepository membroRepository, Clock clock){
        this.livroRepository = livroRepository;
        this.membroRepository = membroRepository;
        this.clock = clock;
    }

    @PostMapping("/emprestimos")
    @ResponseStatus(HttpStatus.CREATED)
    public EmprestimoResponseDTO realizarEmprestimo(@RequestBody EmprestimoRequestDTO request) {
        Livro livroId = livroRepository.buscarPorId(request.livroId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro inexistente"));

        Membro membroId = membroRepository.buscarPorId(request.membroId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Membro inexistente"));

        try {
            Emprestimo response = Emprestimo.criarEmprestimo(livroId, membroId, LocalDate.now(clock));
            return new EmprestimoResponseDTO(response.getId(), response.getDataDevolucao());
        } catch (IllegalStateException exception){
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
    }
}
