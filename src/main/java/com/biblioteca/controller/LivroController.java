package com.biblioteca.controller;

import com.biblioteca.controller.dto.LivroRequestDTO;
import com.biblioteca.controller.dto.LivroResponseDTO;
import com.biblioteca.model.Livro;
import com.biblioteca.service.LivroService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroService livroService;

    public LivroController(LivroService livroService) {
        this.livroService = livroService;
    }

    @PostMapping
    public ResponseEntity<LivroResponseDTO> salvarLivro(@RequestBody LivroRequestDTO request) {
        try  {
            Livro livro = livroService.salvarLivro(request.titulo(), request.autor());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new LivroResponseDTO(
                            livro.getId(),
                            livro.getTitulo(),
                            livro.getAutor(),
                            livro.getStatus()
                    ));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<LivroResponseDTO> buscarLivroPorId(@PathVariable UUID id) {
        return livroService.buscarLivroPorId(id)
                .map(livro -> new LivroResponseDTO(
                        livro.getId(),
                        livro.getTitulo(),
                        livro.getAutor(),
                        livro.getStatus()
                ))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
