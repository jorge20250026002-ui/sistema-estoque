# 📦 Sistema de Estoque

Sistema web de controle de estoque com API REST em Java e Spring Boot, autenticação com perfis de acesso e dashboard em JavaScript.

![Tela do sistema](docs/tela.jpeg)

## Funcionalidades

- Cadastro, edição, consulta e exclusão de produtos (CRUD)
- Busca de produtos por nome
- Registro de entradas e saídas de estoque, com bloqueio de saída quando não há quantidade suficiente
- Histórico das últimas movimentações, com o usuário responsável
- Dashboard com total de produtos, itens em estoque, valor total e quantidade de produtos com estoque baixo
- Gráfico de quantidade por produto comparada ao estoque mínimo
- Login com senhas criptografadas (BCrypt) e dois perfis de acesso:
  - **ADMIN:** pode tudo, incluindo criar, editar e excluir produtos
  - **USER:** pode consultar produtos e registrar movimentações

## Tecnologias

- **Back-end:** Java 17, Spring Boot 3, Spring Web, Spring Security, Spring Data JPA, Bean Validation
- **Banco de dados:** H2 (SQL), salvo em arquivo
- **Front-end:** HTML, CSS e JavaScript puro, com Chart.js para o gráfico
- **Build:** Maven

## Como rodar

Pré-requisito: JDK 17 ou superior e uma IDE com suporte a Java (VS Code com Extension Pack for Java, IntelliJ ou Eclipse).

```bash
git clone https://github.com/jorge20250026002-ui/sistema-estoque.git
```

1. Abra a pasta do projeto na IDE.
2. Aguarde a IDE baixar as dependências do Maven.
3. Abra o arquivo `src/main/java/com/estoque/EstoqueApplication.java` e clique em **Run**.
4. Acesse **http://localhost:8081** no navegador.

> A aplicação usa a porta **8081**. Para mudar, edite `server.port` em `src/main/resources/application.properties`.

## Usuários de teste

| Usuário | Senha     | Perfil |
|---------|-----------|--------|
| admin   | admin123  | ADMIN  |
| user    | user123   | USER   |

> Esses usuários são criados automaticamente na primeira execução, apenas para demonstração.

## Endpoints da API

Todos os endpoints exigem autenticação HTTP Basic.

| Método | Rota                  | Descrição                         | Acesso |
|--------|-----------------------|-----------------------------------|--------|
| GET    | `/api/me`             | Dados do usuário logado           | Logado |
| GET    | `/api/produtos`       | Lista produtos (`?busca=nome`)    | Logado |
| GET    | `/api/produtos/{id}`  | Busca um produto                  | Logado |
| POST   | `/api/produtos`       | Cria um produto                   | ADMIN  |
| PUT    | `/api/produtos/{id}`  | Atualiza um produto               | ADMIN  |
| DELETE | `/api/produtos/{id}`  | Exclui um produto                 | ADMIN  |
| GET    | `/api/movimentacoes`  | Últimas 20 movimentações          | Logado |
| POST   | `/api/movimentacoes`  | Registra entrada ou saída         | Logado |
| GET    | `/api/dashboard`      | Resumo do estoque                 | Logado |

Exemplo:

```bash
curl -u admin:admin123 http://localhost:8081/api/produtos
```

## Estrutura do projeto

```
src/main/java/com/estoque/
├── config/       # Segurança, carga inicial de dados
├── controller/   # Endpoints REST
├── dto/          # Objetos de entrada e saída
├── exception/    # Tratamento de erros
├── model/        # Entidades (Produto, Usuario, Movimentacao)
├── repository/   # Acesso ao banco (Spring Data JPA)
└── service/      # Regras de negócio
src/main/resources/static/   # Front-end (HTML, CSS e JS)
```

## Aprendizados

- Organização de uma API em camadas (controller, service e repository)
- Autenticação e autorização por perfil com Spring Security
- Validação de dados e tratamento padronizado de erros
- Consumo da API pelo front-end com `fetch` e geração de gráficos

## Autor

**Jorge Augusto** — Estudante de Ciência da Computação na UERN
GitHub: [jorge20250026002-ui](https://github.com/jorge20250026002-ui) · LinkedIn: [seu-link-do-linkedin]