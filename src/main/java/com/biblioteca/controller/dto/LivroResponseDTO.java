package com.biblioteca.controller.dto;

import com.biblioteca.model.enums.Status;

import java.util.UUID;

public record LivroResponseDTO(UUID id, String titulo, String autor, Status status) {
}
