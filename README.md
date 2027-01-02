# Encurtador de links

Encurtador com contas de usuário, contagem de cliques, cache e mensageria.

**No ar:** https://encurtador-links-1-pkr9.onrender.com
(plano gratuito: o primeiro acesso pode levar cerca de 1 minuto)

## Funcionalidades
- Cadastro e login com JWT
- Criar, listar, editar e excluir os próprios links
- Contagem de cliques
- Cache no Redis e limite de requisições
- Cliques via Kafka (opcional)

## Tecnologias
- **Back-end:** Java 21, Spring Boot, PostgreSQL, Flyway, Redis, Kafka
- **Front-end:** Angular, Tailwind CSS
- **Infra:** Docker, Docker Compose, nginx, GitHub Actions, Render, Neon
- **Testes:** JUnit, Testcontainers, Cypress

## Como rodar
Precisa de Docker. Crie um arquivo `.env` na raiz:

```
DB_SENHA=escolha-uma-senha
JWT_SEGREDO=um-texto-aleatorio-com-pelo-menos-32-caracteres
```

Depois:

```bash
docker compose up -d --build
```

Acesse http://localhost:8000

## Testes
```bash
cd backend && ./mvnw test          # precisa do Docker ligado
cd frontend && npm ci && npx cypress run   # com o Compose no ar
```

## Diagrama de classes
![Diagrama de classes](docs/diagrama-classes.png)

## Decisões
- **Cache:** se o Redis cair, a busca vai direto ao banco.
- **Kafka:** ligado por variável de ambiente; desligado no site publicado por custo.
