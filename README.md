# NutriFit

## 📋 Descrição do Sistema

O **NutriFit** é uma aplicação web desenvolvida para auxiliar no gerenciamento de saúde, nutrição e bem-estar. O sistema permite que os usuários acompanhem informações importantes do dia a dia, como peso, IMC, consumo de água, calorias, treinos, agendamentos e refeições.

A aplicação possui uma interface intuitiva e organizada, com um Dashboard que reúne um resumo das principais informações do usuário, facilitando o acompanhamento de sua evolução e de suas metas.

---

## 👥 Integrantes

- Renata de Souza Barros da Silveira
- Nicolas Gatti Alves Lino

---

## 🛠️ Tecnologias Utilizadas

### Backend
- Java 17
- Spring Boot 3.3.0
- Spring Web MVC
- Spring Data JPA
- Spring Validation
- Jetty

### Banco de Dados
- H2 Database
- MySQL

### Frontend
- HTML5
- Thymeleaf
- CSS3
- JavaScript
- Lucide Icons

### Gerenciamento de Dependências
- Maven

---

## 🚀 Instruções de Execução

### Pré-requisitos

- Java JDK 17 ou superior instalado.

### Executando o projeto

1. Abra o terminal na pasta raiz do projeto.

2. Execute:

**Linux/macOS**

```bash
./mvnw spring-boot:run
```

**Windows**

```cmd
.\mvnw.cmd spring-boot:run
```

3. Acesse a aplicação pelo navegador:

```
http://localhost:8080/
```

### Console H2

Caso utilize o perfil de desenvolvimento, o banco H2 pode ser acessado em:

```
http://localhost:8080/h2-console
```

Configurações:

- JDBC URL: `jdbc:h2:mem:nutrifitdb`
- Usuário: `sa`
- Senha: *(em branco)*

---

## ✨ Funcionalidades Implementadas

- Dashboard com resumo das informações do usuário.
- Cálculo automático do IMC.
- Gráfico de evolução do peso.
- Controle de consumo diário de calorias.
- Acompanhamento da meta de consumo de água.
- Cadastro, edição e exclusão de usuários, refeições, agendamentos, treinos e metas.
- Diário de alimentação.
- Navegação entre todas as telas utilizando Thymeleaf.
- Validação de formulários no frontend e backend.
- Persistência dos dados utilizando Spring Data JPA.

---

## 🥗 Funcionalidade Extra

A funcionalidade extra implementada foi o **Planejador Semanal de Refeições**.

Ela está integrada à tela de **Refeições** e permite organizar as refeições da semana em uma grade dividida pelos dias da semana e pelos períodos do dia (café da manhã, almoço, lanche e jantar).

Ao cadastrar uma refeição, o usuário pode definir em qual dia e período ela será adicionada. As refeições cadastradas aparecem automaticamente no planejamento semanal e também são consideradas no acompanhamento de calorias exibido no Dashboard.

---

# 📷 Prints do Sistema

## Dashboard

![Dashboard 1](images/dashboard-1.png)

![Dashboard 2](images/dashboard-2.png)

![Dashboard 3](images/dashboard-3.png)

---

## Usuários

![Usuários](images/usuarios.png)

---

## Refeições

![Refeições 1](images/refeicao-1.png)

![Refeições 2](images/refeicao-2.png)

---

## Agendamentos

![Agendamentos](images/agendamentos.png)

---

## Treinos

![Treinos](images/treinos.png)

---

## Metas

![Metas](images/metas.png)