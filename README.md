# Sistema de Gestão da Padaria

Aplicação desktop desenvolvida em Java para apoiar a gestão de uma padaria. O sistema possui interface gráfica em Java Swing e permite acompanhar produtos, vendas, fornecedores, reposição de estoque e movimentações de inventário.

## Funcionalidades

- Dashboard com indicadores gerais e alertas de estoque.
- Cadastro, edição e remoção de tipos de pão.
- Controle de entradas, saídas, devoluções e ajustes de estoque.
- Registro de vendas para clientes e revendedores.
- Fila de vendas pendentes.
- Cadastro e consulta de fornecedores.
- Solicitação e acompanhamento de pedidos de reposição.
- Geração de relatórios de estoque, vendas, reposição e tendências.
- Persistência dos dados em arquivos de texto na pasta `dados`.

## Tecnologias

- Java
- Java Swing
- JDK 21

O projeto pode ser aberto em qualquer IDE com suporte a Java, ou compilado e executado pelo terminal. Não são necessárias bibliotecas externas ou um gerenciador de dependências.

## Estrutura do projeto

```text
Padaria/
├── src/                    # Código-fonte Java
├── dados/                  # Arquivos de dados e históricos
├── out/                    # Artefatos compilados existentes
├── bin/                    # Artefatos compilados
└── README.md
```

## Pré-requisitos

Instale o JDK 21 e confirme a instalação:

```bash
java -version
javac -version
```

## Executando o projeto

### IDE de sua preferência

1. Abra ou importe a pasta do projeto na IDE.
2. Configure o JDK 21 como SDK/JDK do projeto.
3. Marque `src` como diretório de código-fonte, se a IDE não o detectar automaticamente.
4. Execute o método `main` da classe `Padaria.src.Main`.

Os nomes das opções de configuração variam de acordo com a IDE. Não é necessário usar ou instalar uma IDE específica.

### Terminal

Na raiz do projeto, compile todos os arquivos-fonte:

```bash
javac -encoding UTF-8 -d out src/*.java
```

Em seguida, execute a aplicação:

```bash
java -cp out Padaria.src.Main
```

Mantenha o diretório raiz do projeto como diretório de trabalho. Os dados são gravados em `dados/` a partir desse diretório.

## Persistência

A aplicação utiliza arquivos de texto com codificação UTF-8:

| Arquivo | Conteúdo |
|---|---|
| `dados/paes.txt` | Cadastro e estoque dos tipos de pão |
| `dados/historico_vendas.txt` | Histórico de vendas |
| `dados/historico_reposicao.txt` | Histórico de pedidos de reposição |
| `dados/historico_movimentacoes.txt` | Entradas e outras movimentações de estoque |
| `dados/fila_vendas_pendentes.txt` | Vendas aguardando atendimento |
| `dados/relatorios/` | Relatórios exportados pela aplicação |

---

# Bakery Management System

A Java desktop application designed to support bakery management. It features a Java Swing interface for managing products, sales, suppliers, replenishment, and inventory movements.

## Features

- Dashboard with key indicators and stock alerts.
- Create, edit, and remove bread products.
- Track stock entries, sales, returns, and adjustments.
- Record sales for customers and resellers.
- Manage a queue of pending sales.
- Register and view suppliers.
- Create and track replenishment orders.
- Generate stock, sales, replenishment, and trends reports.
- Store data in text files in the `dados` directory.

## Technologies

- Java
- Java Swing
- JDK 21

Open the project in any Java-compatible IDE, or compile and run it from the terminal. No external libraries or dependency manager are required.

## Project structure

```text
Padaria/
├── src/                    # Java source code
├── dados/                  # Data and history files
├── out/                    # Existing compiled artifacts
├── bin/                    # Compiled artifacts
└── README.md
```

## Requirements

Install JDK 21 and verify the installation:

```bash
java -version
javac -version
```

## Running the project

### Using your preferred IDE

1. Open or import the project directory in your IDE.
2. Set JDK 21 as the project's JDK/SDK.
3. Mark `src` as a source directory if the IDE does not detect it automatically.
4. Run the `main` method in the `Padaria.src.Main` class.

Configuration option names vary between IDEs. You do not need to use or install a specific IDE.

### Using the terminal

From the project root, compile all source files:

```bash
javac -encoding UTF-8 -d out src/*.java
```

Then run the application:

```bash
java -cp out Padaria.src.Main
```

Keep the project root as the working directory. The application reads and writes data in `dados/` relative to that directory.

## Data persistence

The application uses UTF-8 text files:

| File | Contents |
|---|---|
| `dados/paes.txt` | Bread products and stock |
| `dados/historico_vendas.txt` | Sales history |
| `dados/historico_reposicao.txt` | Replenishment order history |
| `dados/historico_movimentacoes.txt` | Stock entries and other inventory movements |
| `dados/fila_vendas_pendentes.txt` | Sales awaiting processing |
| `dados/relatorios/` | Reports exported by the application |
