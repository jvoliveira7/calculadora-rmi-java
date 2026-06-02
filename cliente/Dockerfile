# =============================================================================
# DOCKERFILE - CLIENTE RMI
# =============================================================================
# Mesma imagem base do servidor para garantir que ambos rodem com a
# mesma versão da JVM. Consistência de versão é crucial no RMI porque
# a serialização de objetos Java é sensível a diferenças entre versões.
# =============================================================================
FROM eclipse-temurin:17-jdk-jammy

WORKDIR /app

# Copiamos os mesmos arquivos .java do servidor.
# O Cliente precisa de ICalculadora.java (a interface) em tempo de compilação
# para saber "o formato" dos métodos remotos que irá chamar.
# CalculadoraImpl.java também é incluído pois o javac compila tudo junto.
COPY ../src/ .

# Compilação idêntica à do servidor.
# Após o build, teremos os .class de todos os arquivos, mas o contêiner
# só executará o Cliente.
RUN javac *.java

# =============================================================================
# INTERATIVIDADE: -it no docker-compose e stdin_open/tty
# =============================================================================
# O Cliente.java usa Scanner(System.in) para ler números do usuário.
# Para que isso funcione, o contêiner precisa estar com:
#   - stdin_open: true  → mantém o STDIN aberto (equivale ao -i do docker run)
#   - tty: true         → aloca um pseudo-terminal (equivale ao -t do docker run)
# Essas configurações são definidas no docker-compose.yml.
#
# ARGUMENTO "servidor": passamos o nome do serviço Docker como argumento.
# O Cliente.java recebe via args[0] e usa para LocateRegistry.getRegistry(host).
# O Docker resolve "servidor" para o IP correto na rede virtual compartilhada.
# =============================================================================
CMD ["java", "Cliente", "servidor"]
