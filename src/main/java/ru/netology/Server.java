package ru.netology;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    private final List<String> validPaths = List.of("/index.html", "/spring.svg", "/spring.png",
            "/resources.html", "/styles.css", "/app.js",
            "/links.html", "/forms.html", "/classic.html",
            "/events.html", "/events.js");
    private final ExecutorService executorService = Executors.newFixedThreadPool(64);
    private static final int PORT = 9999;

    public Server() {

    }

    public void start() {
        try (final ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);
            while (true) {
                final var socket = serverSocket.accept();
                executorService.submit(() -> connect(socket));
            }
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
    }

    public void connect(Socket socket) {
        try (
                socket;
                final var in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                final var out = new BufferedOutputStream(socket.getOutputStream())
        ) {
            // read only request line for simplicity
            // must be in form GET /path HTTP/1.1
            final var requestLine = in.readLine();
            if (requestLine == null || requestLine.isEmpty()) {
                return;
            }

            final String[] parts = requestLine.split(" ");
            if (parts.length != 3) {
                errorResponse(out);
                return;
            }

            final var method = parts[0];
            final var rawPath = parts[1];


            Request request = new Request(method, rawPath);


            if (!validPaths.contains(request.getPath())) {
                errorResponse(out);
            } else {
                // Передаем request в обработку
                handleRequest(request, out);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleRequest(Request request, BufferedOutputStream out) throws IOException {
        var path = request.getPath();
        var filePath = Path.of(".", "public", path);
        var mimeType = Files.probeContentType(filePath);


        if (request.hasQueryParams()) {
            System.out.println("Query parameters for " + path + ": " + request.getQueryParams());
            // Пример использования getQueryParam
            if (request.getQueryParam("last") != null) {
                System.out.println("Last parameter: " + request.getQueryParam("last"));
            }
        }


        if (path.equals("/classic.html")) {
            final var template = Files.readString(filePath);
            String content;


            if (request.hasQueryParams()) {
                // Можно модифицировать контент на основе параметров
                String format = request.getQueryParam("format");
                String time = LocalDateTime.now().toString();

                if ("short".equals(format)) {
                    time = time.substring(0, 10); // только дата
                }

                content = template.replace("{time}", time);
            } else {
                content = template.replace("{time}", LocalDateTime.now().toString());
            }

            byte[] contentBytes = content.getBytes();
            out.write(okResponse(mimeType, contentBytes.length).getBytes());
            out.write(contentBytes);
        } else {
            final var length = Files.size(filePath);
            out.write(okResponse(mimeType, length).getBytes());
            Files.copy(filePath, out);
        }
        out.flush();
    }

    private void errorResponse(BufferedOutputStream out) throws IOException {
        String response = "HTTP/1.1 404 Not Found\r\n" +
                "Content-Length: 0\r\n" +
                "Connection: close\r\n" +
                "\r\n";
        out.write(response.getBytes());
        out.flush();
    }

    private String okResponse(String mimeType, long length) {
        return "HTTP/1.1 200 OK\r\n" +
                "Content-Type: " + mimeType + "\r\n" +
                "Content-Length: " + length + "\r\n" +
                "Connection: close\r\n" +
                "\r\n";
    }
}