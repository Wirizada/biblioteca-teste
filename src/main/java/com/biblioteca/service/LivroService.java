package com.biblioteca.service;

import com.biblioteca.model.Livro;
import com.biblioteca.repository.LivroRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class LivroService {

    private final LivroRepository livroRepository;

    public LivroService(LivroRepository livroRepository) {
        this.livroRepository = livroRepository;
    }

    public Livro salvarLivro(String titulo, String autor) {
        if (titulo.isBlank() || autor.isBlank()) {
            throw new IllegalArgumentException();
        }

        Livro livroSalvo = Livro.criarLivro(titulo, autor);

        livroRepository.salvar(livroSalvo);
        return livroSalvo;
    }

    public Optional<Livro> buscarLivroPorId(UUID id) {
       return livroRepository.buscarPorId(id);
    }
}
