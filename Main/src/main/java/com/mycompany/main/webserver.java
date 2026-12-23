
package com.mycompany.main;

import java.awt.Desktop;
import java.net.URI;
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

public static void muatTransaksi() {
    try {
        transctioninput.daftar = transactionRepo.findAll();

        System.out.println(
            "Transactions loaded: " +
            transctioninput.daftar.size()
        );

    } catch (IOException e) {
        e.printStackTrace();
    }
}
    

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

                exchange.getResponseHeaders().set(
            "Location",
            "http://localhost:8080/transaksi_input?saved=1"
                );

                exchange.sendResponseHeaders(303, -1);
                

            } catch (Exception e) {
                String pesan = e instanceof NumberFormatException
        ? "Nominal harus angka" : e.getMessage();

exchange.getResponseHeaders().set("Location",
        "/transaksi_input?error=" + java.net.URLEncoder.encode(
                String.valueOf(pesan), StandardCharsets.UTF_8));
exchange.sendResponseHeaders(303, -1);
            } finally {
                exchange.close();
            }
        });

server.createContext("/transaksi_summary", exchange -> {

    if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
        exchange.sendResponseHeaders(405, -1);
        exchange.close();
        return;
    }

    try {
        // 1. Read the HTML template
       Path templatePath = Path.of(
    "src", "main", "java",
    "com", "mycompany", "main",
    "ui", "transaksi_summary.html"
);

        System.out.println(
            "Looking for: " + templatePath.toAbsolutePath()
        );

        String page = Files.readString(templatePath);

        // 2. Build dynamic transaction rows
        // 2. Retrieve Debit and Kredit separately
StringBuilder debitTable = new StringBuilder();
StringBuilder kreditTable = new StringBuilder();

for (transaksi x : transactionRepo.findDebit()) {

    debitTable.append("<tr>");

    debitTable.append("<td>").append(x.getId()).append("</td>");
    debitTable.append("<td>").append(x.getDeskripsi()).append("</td>");
    debitTable.append("<td>").append(x.getJumlah()).append("</td>");

    debitTable.append("</tr>");
}

for (transaksi x : transactionRepo.findKredit()) {

    kreditTable.append("<tr>");

    kreditTable.append("<td>").append(x.getId()).append("</td>");
    kreditTable.append("<td>").append(x.getDeskripsi()).append("</td>");
    kreditTable.append("<td>").append(x.getJumlah()).append("</td>");

    kreditTable.append("</tr>");
}

// 3. Insert rows into HTML template
page = page.replace(
    "<!-- DEBIT_PLACEHOLDER -->",
    debitTable.toString()
);

page = page.replace(
    "<!-- KREDIT_PLACEHOLDER -->",
    kreditTable.toString()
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

    server.createContext("/general_journal", exchange -> {

    if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
        exchange.sendResponseHeaders(405, -1);
        exchange.close();
        return;
    }

    try {
        // 1. Generate fresh ledger data
        generalLedger.generateLedger();

        // 2. Read HTML template
        Path templatePath = Path.of(
            "src", "main", "java",
            "com", "mycompany", "main",
            "ui", "general_journal.html"
        );

        String page = Files.readString(templatePath);

        // 3. Insert generated rows
        page = page.replace(
            "<!-- LEDGER_PLACEHOLDER -->",
            generalDisplay.generateHTML()
        );

        // 4. Send HTML to browser
        byte[] response = page.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", "text/html; charset=UTF-8"
        );

        exchange.sendResponseHeaders(200, response.length);
        exchange.getResponseBody().write(response);

    } catch (Exception e) {

        e.printStackTrace();

        String error = "Unable to generate ledger: " + e.getMessage();
        byte[] response = error.getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(500, response.length);
        exchange.getResponseBody().write(response);

    } finally {
        exchange.close();
    }
});
    server.createContext("/transaksi_input", exchange -> {

    try {
        Path templatePath = Path.of(
            "src", "main", "java",
            "com", "mycompany", "main",
            "ui", "transaksi_input.html"
        );

        String page = Files.readString(templatePath);

        byte[] response = page.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", "text/html; charset=UTF-8"
        );

        exchange.sendResponseHeaders(200, response.length);
        exchange.getResponseBody().write(response);

    } catch (Exception e) {
        e.printStackTrace();
        exchange.sendResponseHeaders(500, -1);

    } finally {
        exchange.close();
    }
});
server.createContext("/index", exchange -> {

    if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
        exchange.sendResponseHeaders(405, -1);
        exchange.close();
        return;
    }

    try {

        // 1. Read HTML template
        Path templatePath = Path.of(
            "src", "main", "java",
            "com", "mycompany", "main",
            "ui", "index.html"
        );

        // 2. Read HTML file
        String html = Files.readString(templatePath);

        // 3. Convert to bytes
        byte[] response = html.getBytes(StandardCharsets.UTF_8);

        // 4. Set content type
        exchange.getResponseHeaders().set(
            "Content-Type",
            "text/html; charset=UTF-8"
        );

        // 5. Send response
        exchange.sendResponseHeaders(200, response.length);
        exchange.getResponseBody().write(response);

    } catch (Exception e) {

        e.printStackTrace();

        String error = "Unable to open General Journal: " + e.getMessage();
        byte[] response = error.getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(500, response.length);
        exchange.getResponseBody().write(response);

    } finally {
        exchange.close();
    }
});

        muatTransaksi();

server.start();

System.out.println("Server running at http://localhost:8080");

// Automatically open website
if (Desktop.isDesktopSupported()) {
    Desktop.getDesktop().browse(
        URI.create("http://localhost:8080/index")
    );
}
    }
}
