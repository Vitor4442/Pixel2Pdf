# Pixel2PDF

API em Spring Boot para receber uploads de imagens, salvar os arquivos localmente, publicar o caminho da imagem em uma fila ActiveMQ e processar essa mensagem com Apache Camel.

## Tecnologias

- Java 21
- Spring Boot 4
- Spring Web MVC
- Spring JMS
- Apache ActiveMQ
- Apache Camel
- iText 7
- Maven
- Docker Compose

## Fluxo da Aplicacao

```text
Cliente envia imagem
        |
        v
POST /api/uploads/images
        |
        v
Pixel2Service salva a imagem em file.upload-dir
        |
        v
Publica o caminho da imagem na fila image.upload.queue
        |
        v
ImageToPdfRoute consome a fila com Camel
        |
        v
PdfService processa o caminho e retorna o caminho do PDF
```

## Estrutura Principal

- `Pixel2PdfApplication`: classe principal da aplicacao.
- `Pixel2Pdf`: controller REST do upload.
- `Pixel2Service`: valida, salva a imagem e publica a mensagem na fila.
- `ImageToPdfRoute`: rota Camel que consome mensagens da fila.
- `PdfService`: servico responsavel pela conversao para PDF.
- `GlobalExceptionHandler`: tratamento centralizado de erros da API.

## Configuracao

Arquivo principal:

```properties
spring.application.name=Pixel2PDFs
server.port=9082

spring.activemq.broker-url=tcp://localhost:61616
spring.activemq.user=admin
spring.activemq.password=admin

file.upload-dir=/home/jos-vitor/Imagens
app.queue.image-upload=image.upload.queue
```

Variaveis importantes:

- `server.port`: porta da API.
- `spring.activemq.broker-url`: endereco do ActiveMQ.
- `file.upload-dir`: diretorio onde as imagens sao salvas.
- `app.queue.image-upload`: nome da fila usada no upload.

## Subindo o ActiveMQ

O projeto possui um `docker-compose.yml` com ActiveMQ.

```bash
docker compose up -d
```

Portas expostas:

- `61616`: conexao JMS.
- `8161`: interface web do ActiveMQ.

Credenciais configuradas:

```text
usuario: admin
senha: admin
```

## Rodando a Aplicacao

```bash
./mvnw spring-boot:run
```

A API ficara disponivel em:

```text
http://localhost:9082
```

## Endpoint de Upload

### Enviar imagem

```http
POST /api/uploads/images
Content-Type: multipart/form-data
```

Campo esperado:

```text
file
```

Exemplo com `curl`:

```bash
curl -X POST http://localhost:9082/api/uploads/images \
  -F "file=@/caminho/para/imagem.png"
```

Resposta esperada:

```text
Image uploaded successfully and sent to queue: /home/jos-vitor/Imagens/imagem.png
```

Depois disso, a rota Camel consome a mensagem da fila e chama o `PdfService`.

## Fila ActiveMQ

Fila usada:

```text
image.upload.queue
```

Produtor:

```java
jmsTemplate.convertAndSend(imageUploadQueue, filepath);
```

Consumer Camel:

```java
from("jms:queue:{{app.queue.image-upload}}")
    .routeId("image-to-pdf-route")
    .log("Imagem recebida da fila: ${body}")
    .bean(pdfService, "convertImageToPdf")
    .log("PDF gerado em: ${body}");
```

## Testes

Para executar os testes:

```bash
./mvnw test
```

## Observacao

O `PdfService` e o ponto central para implementar ou evoluir a conversao real da imagem para PDF. Atualmente a rota Camel ja esta preparada para consumir a fila e delegar esse processamento para esse servico.
