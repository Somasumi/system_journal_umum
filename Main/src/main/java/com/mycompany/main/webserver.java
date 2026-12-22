
package com.mycompany.main;

import java.nio.file.Files;
import java.nio.file.Path;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class webserver {

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8080), 0
        );

        server.createContext("/transaksi", exchange -> {

            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            String data = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
            );

            String[] fields = data.split("&");

            Map<String, String> values = new HashMap<>();

            for (String field : fields) {
                String[] pair = field.split("=", 2);

                if (pair.length == 2) {
                    values.put(
                        URLDecoder.decode(pair[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(pair[1], StandardCharsets.UTF_8)
                    );
                }
            }

            
            String idTetap = values.get("id_tetap");
            String idPelengkap = values.get("id_pelengkap");
            String desk = values.get("desc");
            String jumlahText = values.get("jumlah");

            
            try {
                int nominal = Integer.parseInt(jumlahText);

                transctioninput.tambahTransaksi(
                    idTetap,
                    idPelengkap,
                    desk,
                    nominal
                );

                System.out.println("Transaction added!");

                String response = "Transaction successfully saved!";
                exchange.getResponseHeaders().set(
            "Location",
            "http://127.0.0.1:5500/Main/src/main/java/com/mycompany/main/ui/transaksi_input.html?saved=1"
                );

                exchange.sendResponseHeaders(303, -1);
                exchange.getResponseBody().write(
                    response.getBytes(StandardCharsets.UTF_8)
                );

            } catch (Exception e) {
                String response = "Invalid transaction data!";
                exchange.sendResponseHeaders(
                    400, response.getBytes(StandardCharsets.UTF_8).length
                );
                exchange.getResponseBody().write(
                    response.getBytes(StandardCharsets.UTF_8)
                );
            } finally {
                exchange.close();
            }
        });

server.createContext("/transaksi_summary", exchange -> {

    if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
        exchange.sendResponseHeaders(405, -1);
        exchange.close();
        return;
    }

    try {
        // 1. Read the HTML template
       Path templatePath = Path.of(
    "Main", "src", "main", "java",
    "com", "mycompany", "main",
    "ui", "transaksi_summary.html"
);

        System.out.println(
            "Looking for: " + templatePath.toAbsolutePath()
        );

        String page = Files.readString(templatePath);

        // 2. Build dynamic transaction rows
        StringBuilder table = new StringBuilder();

        for (transaksi x : transctioninput.daftar) {

            table.append("<tr>");

            table.append("<td>").append(x.getId()).append("</td>");
            table.append("<td>").append(x.getDeskripsi()).append("</td>");
            table.append("<td>").append(x.getTipe()).append("</td>");
            table.append("<td>").append(x.getJumlah()).append("</td>");

            table.append("</tr>");
        }

        // 3. Insert rows into HTML template
        page = page.replace(
            "<!-- TABLE_PLACEHOLDER -->",
            table.toString()
        );

        // 4. Send completed HTML to browser
        byte[] response = page.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", "text/html; charset=UTF-8"
        );

        exchange.sendResponseHeaders(200, response.length);

        exchange.getResponseBody().write(response);

    } catch (Exception e) {

        e.printStackTrace();

        String error = "Unable to generate transaction summary: "
            + e.getMessage();

        byte[] response = error.getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(500, response.length);
        exchange.getResponseBody().write(response);

    } finally {
        exchange.close();
    }
});
        server.start();

        System.out.println("Server running at http://localhost:8080");
    }
}
