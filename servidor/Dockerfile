# =============================================================================
# DOCKERFILE - SERVIDOR RMI
# =============================================================================
# Usamos a imagem oficial do OpenJDK 17 (versão slim para menor tamanho).
# O "17-jdk-slim" inclui o compilador (javac), essencial para compilarmos
# o código-fonte DENTRO do contêiner, garantindo compatibilidade total.
# =============================================================================
FROM eclipse-temurin:17-jdk-jammy

# Define o diretório de trabalho dentro do contêiner.
# Todos os comandos seguintes serão executados a partir daqui.
WORKDIR /app

# Copia todos os arquivos .java da pasta src/ do projeto para dentro do contêiner.
# Precisamos de TODOS os 4 arquivos pois eles têm dependências entre si:
#   - CalculadoraImpl.java depende de ICalculadora.java
#   - Servidor.java depende de ICalculadora.java e CalculadoraImpl.java
COPY ../src/ .

# Compila todos os arquivos Java de uma só vez com 'javac *.java'.
# O '.' no final instrui o compilador a gerar os .class no diretório atual (/app).
# Compilar dentro do Docker evita problemas de versão do JDK entre máquinas.
RUN javac *.java

# Expõe a porta 1099, que é a porta padrão e universal do Java RMI Registry.
# Sem essa porta, nenhum cliente consegue localizar os serviços registrados.
EXPOSE 1099

# =============================================================================
# CONFIGURAÇÃO CRÍTICA DE REDE RMI: -Djava.rmi.server.hostname
# =============================================================================
# O PROBLEMA: O RMI, por padrão, anuncia o IP interno da JVM para os clientes.
# Dentro do Docker, esse IP é o da interface de rede virtual do contêiner
# (ex: 172.17.0.2), que é INVISÍVEL para outros contêineres ou para o host.
# O cliente tentaria se conectar a esse IP e falharia com "Connection refused".
#
# A SOLUÇÃO: Forçamos o servidor a anunciar seu nome de serviço Docker
# ("servidor") como endereço de conexão, em vez do IP interno.
# O Docker Compose cria uma rede virtual onde os contêineres se resolvem
# pelo nome do serviço — então "servidor" resolve corretamente para
# o IP do contêiner do servidor, de dentro do contêiner do cliente.
# =============================================================================
CMD ["java", "-Djava.rmi.server.hostname=servidor", "Servidor"]
