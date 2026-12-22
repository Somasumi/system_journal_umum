/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.main;

/**
 *
 * @author Asus
 */
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
public class generalDisplay {
    private static final Path FILE_PATH =
    Path.of("Main", "data", "general_ledger.txt");

    public static String generateHTML() throws IOException {

    StringBuilder rows = new StringBuilder();

    for (String line : Files.readAllLines(FILE_PATH)) {

        if (line.startsWith("AccountID")) {
            continue;
        }

        String[] data = line.split("\\|", -1);

        rows.append("<tr>");

        for (String value : data) {
            rows.append("<td>")
                .append(value)
                .append("</td>");
        }

        rows.append("</tr>");
    }

    return rows.toString();
}

}
