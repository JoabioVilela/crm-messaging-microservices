# CRM - Gestão do Relacionamento com o Cliente

## Sistema distribuído baseado em arquitetura de microsserviços, desenvolvido com Java e Spring Boot, com comunicação assíncrona via RabbitMQ, infraestrutura containerizada, CI/CD e recursos de monitoramento e observabilidade.

## Visão Geral da Arquitetura

O diagrama a seguir apresenta a arquitetura da solução, destacando seus principais componentes, microsserviços, fluxos de comunicação, infraestrutura de mensageria, camada de persistência e recursos de observabilidade.

A solução adota uma arquitetura baseada em microsserviços, utilizando **Java, Spring Boot, RabbitMQ, MySQL, Prometheus e Grafana**, com foco em modularidade, comunicação assíncrona, persistência de dados e monitoramento da aplicação.

<img width="4196" height="7972" alt="joabiovilela-crm-messaging-microservices-diagram" src="https://github.com/user-attachments/assets/db3915ad-8a37-47c8-a2f5-f6abc17807a7" />

### Legenda

- **Linha contínua:** fluxo direto de execução, chamada, delegação ou processamento entre componentes.
- **Linha pontilhada:** relacionamento indireto, integração, responsabilidade complementar ou fluxo de dados entre componentes.


## Demonstração de funcionamento
<img width="1849" height="1077" alt="image" src="https://github.com/user-attachments/assets/92e533c8-58f7-4379-8e1b-197be4d6c7bf" />

## Índice

- [Visão Geral da Arquitetura](#visão-geral-da-arquitetura)
- [Demonstração de funcionamento](#demonstração-de-funcionamento)
- [Descrição](#descrição)
- [Endpoints da API](#endpoints-da-api)
- [Autenticação e Credenciais de Acesso](#autenticação-e-credenciais-de-acesso)
- [Tecnologias e Ferramentas](#tecnologias-e-ferramentas)
- [Estrutura do Projeto](#estrutura-do-projeto)
  - [Configuração](#configuração)
  - [Requisito](#requisito)
  - [Mensageria](#mensageria)
  - [Relacionamentos](#relacionamentos)
- [Como Executar](#como-executar)
- [Testes Automatizados](#testes-automatizados)
- [Implementações Futuras](#implementações-futuras)
- [Contato](#contato)


## Descrição

Este repositório contém uma aplicação web escalável desenvolvida em **Java 21**, projetada para gerenciar um sistema CRM. Nela, há 2 microsserviços:

- Gestão de Clientes e Tickets
- Notificação

A aplicação oferece **endpoints RESTful** que permitem realizar operações CRUD (Criar, Ler, Atualizar e Excluir) em registros de clientes e tickets, com um relacionamento **OneToMany** (um cliente para muitos tickets).

Ao realizar um novo cadastro, uma mensagem é enviada via **RabbitMQ** para um microsserviço de notificação, que informa ao usuário vinculado ao cadastro.

A aplicação inclui recursos como:

- Mensageria com **Dead Letter Queue** e 3 níveis de resiliência.
- Validações e tratamento de exceções.
- Autenticação com **Basic Auth** e controle de acesso.
- Uso de **DTOs** e **Mapper** para abstração e eficiência, entre outros.

---


## Endpoints da API

**Base URL:** `http://localhost:9091`

| Método | Endpoint | Descrição | Parâmetros |
|:---:|---|---|---|
| `GET` | `/api/clients` | Listar todos os clientes | — |
| `GET` | `/api/clients/{id}` | Buscar cliente por ID | `id` |
| `GET` | `/api/clients/searchByName` | Pesquisar clientes por nome | `name` |
| `GET` | `/api/clients/searchByCpf` | Pesquisar cliente por CPF | `cpf` |
| `GET` | `/api/clients/searchByTelefone` | Pesquisar cliente por telefone | `telefone` |
| `GET` | `/api/clients/searchByIntegrada` | Pesquisar cliente por integrada | `integrada` |
| `POST` | `/api/clients` | Cadastrar cliente | Body JSON |
| `PUT` | `/api/clients/{id}` | Atualizar cliente | `id` + Body JSON |
| `DELETE` | `/api/clients/{id}` | Excluir cliente | `id` |

### Exemplos de requisições

#### 1. Listar todos os clientes

```http
GET http://localhost:9091/api/clients
```

#### 2. Buscar cliente por ID

```http
GET http://localhost:9091/api/clients/3
```

**Query Parameters:**

| Parameter | Value |
|---|---|
| `id` | `3` |

#### 3. Pesquisar por nome

```http
GET http://localhost:9091/api/clients/searchByName?name=Cliente%202
```

**Query Parameters:**

| Parameter | Value |
|---|---|
| `name` | `Cliente 2` |

#### 4. Pesquisar por CPF

```http
GET http://localhost:9091/api/clients/searchByCpf?cpf=12345678902
```

**Query Parameters:**

| Parameter | Value |
|---|---|
| `cpf` | `12345678902` |

#### 5. Pesquisar por telefone

```http
GET http://localhost:9091/api/clients/searchByTelefone?telefone=71986939934
```

**Query Parameters:**

| Parameter | Value |
|---|---|
| `telefone` | `71986939934` |

#### 6. Pesquisar por integrada

```http
GET http://localhost:9091/api/clients/searchByIntegrada?integrada=true
```

**Query Parameters:**

| Parameter | Value |
|---|---|
| `integrada` | `true` |


#### 7. Cadastrar cliente

**Method:** `POST`

**URL:**
```http
POST http://localhost:9091/api/clients
```

**Content-Type:** `application/json`

**Request Body:**

```json
{
  "name": "Joabio de Jesus Vilela",
  "cpf": "02580455310",
  "telefone": "11998582365",
  "category": "Ouro",
  "tickets": [
    {
      "title": "Ticket 6s",
      "descricao": "Lorem ipsum dolor sit amet. Ex sequi sapiente eos dolor aperiam non consequatur laborum hic dolore repudiandae aut placeat blanditiis. Et ducimus quidem aut voluptatum quidem aut galisum neque."
    },
    {
      "title": "Ticket s7",
      "descricao": "Lorem ipsum dolor sit amet. Ex sequi sapiente eos dolor aperiam non consequatur laborum hic dolore repudiandae aut placeat blanditiis. Et ducimus quidem aut voluptatum quidem aut galisum neque."
    }
  ]
}
```

#### 8. Atualizar cliente

**Method:** `PUT`

**URL:**
```http
PUT http://localhost:9091/api/clients/5
```

**Query Parameters:**

| Parameter | Value |
|---|---|
| `id` | `5` |

**Content-Type:** `application/json`

**Request Body:**

```json
{
  "name": "Joabio Vilela",
  "cpf": "02580455310",
  "telefone": "11998582365",
  "category": "Ouro",
  "tickets": [
    {
      "title": "Ticket 6s",
      "descricao": "Lorem ipsum dolor sit amet. Ex sequi sapiente eos dolor aperiam non consequatur laborum hic dolore repudiandae aut placeat blanditiis. Et ducimus quidem aut voluptatum quidem aut galisum neque."
    },
    {
      "title": "Ticket s7",
      "descricao": "Lorem ipsum dolor sit amet. Ex sequi sapiente eos dolor aperiam non consequatur laborum hic dolore repudiandae aut placeat blanditiis. Et ducimus quidem aut voluptatum quidem aut galisum neque."
    }
  ]
}
```

#### 9. Excluir cliente

```http
DELETE http://localhost:9091/api/clients/3
```

**Query Parameters:**

| Parameter | Value |
|---|---|
| `id` | `3` |

> **Documentação interativa:** para visualizar os contratos da API e testar os endpoints, acesse o [Swagger UI](http://localhost:9091/swagger-ui/index.html).

---


## Autenticação e Credenciais de Acesso

A API utiliza **Spring Security** com autenticação HTTP Basic. Os usuários são armazenados em memória (`InMemoryUserDetailsManager`), com credenciais predefinidas para fins de demonstração.

### Usuários disponíveis

| Usuário | Senha | Perfil |
|---|---|---|
| `user1` | `password1` | USER |
| `user2` | `password2` | ADMIN |

### Como autenticar

Ao realizar requisições aos endpoints protegidos, informe as credenciais utilizando o mecanismo **Basic Auth**.

**Exemplo com cURL:**

```bash
curl -u user1:password1 http://localhost:9091/api/clients
```

---


## Tecnologias e Ferramentas

**Linguagem**
- Java 21

**Framework e Componentes Spring**
- Spring Boot 3.4.13
- Spring Web
- Spring Security
- Spring Data JPA
- Spring Validation
- Hibernate

**Persistência de Dados**
- MySQL

**Mensageria e Resiliência**
- RabbitMQ
- Spring AMQP
- Spring Retry

**API e Documentação**
- RESTful API
- Springdoc OpenAPI
- Swagger UI
- Jackson

**Monitoramento, Observabilidade e Logging**
- Spring Boot Actuator
- Micrometer
- Prometheus
- Grafana
- Log4j2

**Testes Automatizados**
- JUnit 5
- Mockito
- AssertJ

**Infraestrutura, DevOps e Orquestração**
- Docker
- Docker Compose
- Jenkins
- Kubernetes

**Build e Gerenciamento de Dependências**
- Apache Maven
- Maven Wrapper

**Bibliotecas Auxiliares**
- Lombok

---


## Estrutura do Projeto

### Configuração

- As configurações estão no arquivo: `src/main/resources/application-dev.properties`
- O arquivo `docker-compose.yaml` na raiz do projeto contém os serviços.

---


### Requisito

Certifique-se de que você tenha o seguinte instalado em sua máquina:

- Docker e Docker Compose

---

### Mensageria

Mensagens são gerenciadas com RabbitMQ e incluem:
- **Dead Letter** Queue para processamento de mensagens não entregues.
- 3 níveis de resiliência para alta disponibilidade.

---

### Relacionamentos

- Gerenciamento de relacionamento **OneToMany** entre clientes e tickets.

---


## Como Executar

### 1. Clone o repositório

bash

`git clone <URL_DO_REPOSITORIO>`

`cd <PASTA_DO_REPOSITORIO>`

isto é:

`git clone git@github.com:JoabioVilela/crm-messaging-microservices.git`

`cd crm-messaging-microservices`

### 2. Inicie os serviços
   
`docker compose up -d --build`

O microsserviço (Microsserviço CRM Messaging - Backend Java API RESTful) estará disponível em:

`http://localhost:9091`

No ato da inicialização é realizado o cadastro de alguns clientes. Veja em:

`http://localhost:9091/api/clients`

<img width="1602" height="1074" alt="image" src="https://github.com/user-attachments/assets/4725d874-e346-4253-857a-f5d418e9beee" />

Certifique-se de clonar e inicializar o microsserviço de notificação SMS, disponível no repositório: [https://github.com/JoabioVilela/notificacao-sms](https://github.com/JoabioVilela/notificacao-sms)

Observação: esta etapa será melhorada, pois implementei pipeline CI/CD e orquestração de contêineres Jenkins e Kubernetes.

### 3. Acesse o Swagger UI

A documentação interativa dos endpoints pode ser acessada em:

`http://localhost:9091/swagger-ui/index.html`

Exemplo de visualização do Swagger:

![image](https://github.com/user-attachments/assets/9de90841-7058-4853-ae15-c0d96f8faa15)

### 4. Monitoramento com Prometheus

Monitoramento configurado, implementado e funcionando.

Como exemplo, há uma métrica chamada `crm.clients.created` que monitora o `Número de clientes criados`

Disponível em `http://localhost:9091/actuator/metrics/crm.clients.created`

<img width="518" height="392" alt="image" src="https://github.com/user-attachments/assets/9a19b276-f0c0-4676-a895-dfd5566a5e6c" />


### 5. Observabilidade com Grafana

Observabilidade configurada, implementada e funcionando.

Acesse o Grafana em `http://localhost:3000`

Atribua o nome e porta do serviço prometheus, conforme Docker Compose, ao campo URL do servidor:  

<img width="744" height="613" alt="image" src="https://github.com/user-attachments/assets/d4ffafeb-a7d9-44f2-886f-b3eafa76603e" />


Como exemplo, há uma métrica chamada `crm_clients_total`, que permite observar o `Número total de clientes cadastrados`

<img width="1600" height="915" alt="image" src="https://github.com/user-attachments/assets/36d7ca82-28d4-4b00-a6d4-45357c4f3a7a" />

---


## Testes Automatizados

O projeto utiliza **JUnit 5**, **Mockito** e **AssertJ** para implementação de testes automatizados, verificando regras de negócio, comportamentos dos serviços, interações entre dependências e tratamento de exceções.

**Executando os testes**

Na raiz do projeto, execute:
  ```bash
  ./mvnw test
  ```
  
**Resultado da execução**

A última execução apresentou os seguintes resultados:

<img width="1566" height="46" alt="image" src="https://github.com/user-attachments/assets/e52208e7-c14e-4efd-b9fc-d4bb62040218" />
<img width="1566" height="361" alt="image" src="https://github.com/user-attachments/assets/79c507ce-fb02-45a6-bde5-cf52434bb75c" />

---


## Implementações Futuras

- Frontend com Angular ou React.js

- Microsserviços:

    - Automação de Marketing;
    - Relatórios;
    - Análise Preditiva;
    - Outros.

---


## Contato

Se precisar de suporte ou encontrar problemas, entre em contato ou abra uma **Issue** neste repositório.

Atenciosamente,

Joabio Vilela

JoabioVilela@proton.me

[https://www.linkedin.com/in/joabiovilela](https://www.linkedin.com/in/joabiovilela)
