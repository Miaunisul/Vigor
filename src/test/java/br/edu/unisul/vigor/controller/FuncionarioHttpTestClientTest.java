package br.edu.unisul.vigor.controller;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FuncionarioHttpTestClientTest {

    @Test
    void getUsaLocationAbsolutoSemConcatenarNovamenteAOrigem() throws Exception {
        AtomicReference<String> caminhoRecebido = new AtomicReference<>();
        HttpServer servidor = HttpServer.create(new InetSocketAddress(0), 0);
        servidor.createContext("/", requisicao -> {
            caminhoRecebido.set(requisicao.getRequestURI().toString());
            byte[] corpo = "histórico".getBytes(StandardCharsets.UTF_8);
            requisicao.sendResponseHeaders(200, corpo.length);
            try (var resposta = requisicao.getResponseBody()) {
                resposta.write(corpo);
            }
        });
        servidor.start();

        try (FuncionarioHttpTestClient cliente =
                     new FuncionarioHttpTestClient(servidor.getAddress().getPort())) {
            String location = URI.create("http://localhost:" + servidor.getAddress().getPort())
                    .resolve("/atividades?membroId=984&dataInicial=2026-11-10")
                    .toString();

            var resposta = cliente.get(location);

            assertEquals(200, resposta.statusCode());
            assertEquals("histórico", resposta.body());
            assertEquals("/atividades?membroId=984&dataInicial=2026-11-10", caminhoRecebido.get());
        } finally {
            servidor.stop(0);
        }
    }
}
