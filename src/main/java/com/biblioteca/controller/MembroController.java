package com.biblioteca.controller;

import com.biblioteca.controller.dto.MembroRequestDTO;
import com.biblioteca.controller.dto.MembroResponseDTO;
import com.biblioteca.model.Membro;
import com.biblioteca.service.MembroService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/membros")
public class MembroController {

    private final MembroService membroService;

    public MembroController(MembroService membroService) {
        this.membroService = membroService;
    }

    @PostMapping
    public ResponseEntity<MembroResponseDTO> salvarMembro(@RequestBody MembroRequestDTO request) {
        try  {
            Membro membro = membroService.salvarMembro(request.nome(), request.cpf());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new MembroResponseDTO(
                            membro.getId(),
                            membro.getNome()
                    ));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<MembroResponseDTO> buscarMembroPorId(@PathVariable UUID id) {
        return membroService.buscarMembroPorId(id)
                .map(membro -> new MembroResponseDTO(
                        membro.getId(),
                        membro.getNome()
                ))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
