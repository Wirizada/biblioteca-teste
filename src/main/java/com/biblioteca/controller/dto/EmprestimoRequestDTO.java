package com.biblioteca.controller.dto;

import java.util.UUID;

public record EmprestimoRequestDTO(UUID livroId, UUID membroId) {
}
