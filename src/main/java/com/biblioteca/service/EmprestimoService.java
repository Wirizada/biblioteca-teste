package com.biblioteca.service;

import com.biblioteca.exception.LivroNaoEncontradoException;
import com.biblioteca.exception.MembroNaoEncontradoException;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Livro;
import com.biblioteca.model.Membro;
import com.biblioteca.repository.LivroRepository;
import com.biblioteca.repository.MembroRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class EmprestimoService {

    private final LivroRepository livroRepository;
    private final MembroRepository membroRepository;
    private final Clock clock;

    public EmprestimoService(LivroRepository livroRepository, MembroRepository membroRepository,
                             Clock clock) {
        this.livroRepository = livroRepository;
        this.membroRepository = membroRepository;
        this.clock = clock;
    }

    public Emprestimo realizarEmprestimo(UUID livroId, UUID membroId) {
        Livro livro = livroRepository.buscarPorId(livroId)
                .orElseThrow(() -> new LivroNaoEncontradoException("Livro inexistente"));

        Membro membro = membroRepository.buscarPorId(membroId)
                .orElseThrow(() -> new MembroNaoEncontradoException("Membro inexistente"));

        return Emprestimo.criarEmprestimo(livro, membro, LocalDate.now(clock));
    }
}
