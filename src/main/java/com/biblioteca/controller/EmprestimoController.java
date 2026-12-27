package com.biblioteca.controller;

import com.biblioteca.controller.dto.EmprestimoRequestDTO;
import com.biblioteca.controller.dto.EmprestimoResponseDTO;
import com.biblioteca.exception.LivroNaoEncontradoException;
import com.biblioteca.exception.MembroNaoEncontradoException;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.repository.*;
import com.biblioteca.service.EmprestimoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final EmprestimoService emprestimoService;

    public EmprestimoController(EmprestimoService emprestimoService){
        this.emprestimoService = emprestimoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmprestimoResponseDTO realizarEmprestimo(@RequestBody EmprestimoRequestDTO request) {
        try {
            Emprestimo emprestimo = emprestimoService.realizarEmprestimo(request.livroId(), request.membroId());
            return new EmprestimoResponseDTO(emprestimo.getId(), emprestimo.getDataDevolucao());
        } catch (IllegalStateException exception){
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        } catch (LivroNaoEncontradoException | MembroNaoEncontradoException exception){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage());
        }
    }
}
