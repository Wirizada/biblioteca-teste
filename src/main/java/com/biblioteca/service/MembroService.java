package com.biblioteca.service;

import com.biblioteca.model.Membro;
import com.biblioteca.repository.MembroRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class MembroService {

    private final MembroRepository membroRepository;

    public MembroService(MembroRepository membroRepository) {
        this.membroRepository = membroRepository;
    }

    public Membro salvarMembro (String nome, String cpf) {
        if (nome.isBlank() || cpf.isBlank()) {
            throw new IllegalArgumentException();
        }

        Optional<Membro> membroExistente = membroRepository.buscarPorCPF(cpf);

        if (membroExistente.isPresent()) {
            throw new IllegalStateException("CPF já utilizado");
        }

        Membro membroSalvo = Membro.criarMembro(nome, cpf);

        membroRepository.salvar(membroSalvo);
        return membroSalvo;
    }

    public Optional<Membro> buscarMembroPorId(UUID id) {
        return membroRepository.buscarPorId(id);
    }
}
