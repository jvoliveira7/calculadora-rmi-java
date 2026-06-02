# Calculadora Distribuída — Java RMI + Docker

## Estrutura do Projeto

```
calculadora-rmi/
├── src/
│   ├── ICalculadora.java      # Interface remota (contrato RMI)
│   ├── CalculadoraImpl.java   # Implementação dos cálculos
│   ├── Servidor.java          # Sobe o Registry e registra o serviço
│   └── Cliente.java           # Localiza o servidor e chama os métodos
│
├── servidor/
│   └── Dockerfile             # Compila e executa o Servidor
│
├── cliente/
│   └── Dockerfile             # Compila e executa o Cliente (interativo)
│
├── docker-compose.yml         # Orquestra os dois contêineres
└── README.md                  # Este arquivo
```

---

## Como Subir a Infraestrutura

### Passo 1 — Build e subir o Servidor em background

```bash
docker-compose up --build -d servidor
```

O flag `-d` (detached) faz o servidor rodar em background. Aguarde ~3 segundos para o RMI Registry estar pronto.

Para confirmar que o servidor está de pé:
```bash
docker-compose logs servidor
# Você deve ver: "Servidor RMI da Calculadora pronto e rodando na porta 1099..."
```

---

### Passo 2 — "Atachar" no Cliente para usar a calculadora

Este é o passo mais importante. O cliente precisa de um terminal interativo.

```bash
docker-compose run --rm cliente
```

> `run` inicia um contêiner do serviço `cliente` já conectado ao seu terminal.  
> `--rm` remove o contêiner automaticamente após ele terminar (mantém tudo limpo).

Você verá algo assim:
```
Tentando conectar ao Servidor RMI em: servidor
Conexão estabelecida com sucesso!

Digite o primeiro número: _
```

Digite os números e veja os resultados chegando do servidor remoto.

---

### Alternativa: subir tudo junto e depois atachar

```bash
# Sobe os dois ao mesmo tempo (servidor em background, cliente fica "em espera")
docker-compose up --build -d

# Aí você abre o terminal interativo do cliente
docker attach calculadora-rmi-cliente-1
```

> Para sair do `docker attach` sem matar o contêiner: `Ctrl + P` depois `Ctrl + Q`.

---

### Para derrubar tudo

```bash
docker-compose down
```

---

## Arquitetura e Decisões Técnicas

### Por que `-Djava.rmi.server.hostname=servidor`?

Quando um cliente Java RMI faz `lookup()` no Registry, o servidor responde com
um **objeto stub** que contém o endereço IP para o cliente se conectar diretamente.

Dentro do Docker, a JVM do servidor detecta seu próprio IP como o da interface
de rede virtual (ex: `172.20.0.3`). Esse endereço é privado à rede do Docker e
**invisível** para qualquer cliente fora dessa rede — ou mesmo para clientes
dentro da rede que não conhecem aquele IP.

A propriedade `-Djava.rmi.server.hostname=servidor` força o servidor a anunciar
o nome `servidor` no stub. O Docker resolve esse nome via DNS interno para o
IP correto do contêiner, e a conexão funciona.

**Sem essa propriedade:** `java.rmi.ConnectException: Connection refused`  
**Com essa propriedade:** comunicação transparente entre contêineres.

### Por que compilar dentro do Dockerfile?

Compilar com `javac *.java` no `RUN` do Dockerfile garante que os bytecodes
(`.class`) são gerados pela **mesma versão da JVM** que vai executá-los.
Isso evita o erro `UnsupportedClassVersionError` que ocorre quando o `.class`
foi gerado com Java 17 e a JVM do contêiner é Java 8 (ou vice-versa).

### Por que `stdin_open: true` e `tty: true`?

O `Cliente.java` usa `Scanner(System.in)` para ler a entrada do usuário.
Por padrão, contêineres Docker não mantêm o STDIN aberto nem alocam terminal.
Sem essas flags, o Scanner não recebe os dados digitados e o programa trava.
