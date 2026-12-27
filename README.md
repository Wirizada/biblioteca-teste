# Biblioteca

API REST em Java com Spring Boot para cadastrar e consultar livros de uma biblioteca e registrar empréstimos. Os dados ficam em memória: ao desligar a aplicação, eles somem.

## Como rodar

Precisa de Java 21 e Maven.

```powershell
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

## Cadastrar um livro

Com a aplicação no ar, em outro terminal (PowerShell):

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/livros -ContentType "application/json" -Body '{"titulo": "Iracema", "autor": "Jose de Alencar"}'
```

A resposta traz o `id` do livro. Para consultar depois, troque `ID_DO_LIVRO` por ele:

```powershell
Invoke-RestMethod -Uri http://localhost:8080/livros/ID_DO_LIVRO
```
