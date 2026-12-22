
package com.mycompany.main;

import java.util.Map;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class generalLedger {

    private static final Path FILE_PATH =
        Path.of("Main", "data", "general_ledger.txt");

    public static void generateLedger() throws IOException {

        ArrayList<transaksi> transactions =
            transactionRepo.findAll();

        // Sort by Account ID
        transactions.sort((a, b) -> {
            String[] idA = a.getId().split("-");
            String[] idB = b.getId().split("-");

            int mainA = Integer.parseInt(idA[0]);
            int mainB = Integer.parseInt(idB[0]);

            int compareMain = Integer.compare(mainA, mainB);

            if (compareMain != 0) {
                return compareMain;
            }

            int subA = Integer.parseInt(idA[1]);
            int subB = Integer.parseInt(idB[1]);

            return Integer.compare(subA, subB);
        });

        // Prepare aggregation map
        Map<String, int[]> grouped = new java.util.LinkedHashMap<>();

        // Collect matching transactions
        for (transaksi data : transactions) {

            String accountID = data.getId();
            String description = data.getDeskripsi();

            String key = accountID + "|" + description;

            int[] amounts = grouped.getOrDefault(
                key, new int[]{0, 0}
            );

            if (data.getTipe().equalsIgnoreCase("Debit")) {
                amounts[0] += data.getJumlah();
            } else if (data.getTipe().equalsIgnoreCase("Kredit")) {
                amounts[1] += data.getJumlah();
            }

            grouped.put(key, amounts);
        }

        StringBuilder ledger = new StringBuilder();

        ledger.append(
            "AccountID|AccountType|Description|Debit|Kredit"
        ).append(System.lineSeparator());

        for (Map.Entry<String, int[]> entry : grouped.entrySet()) {

    String[] details = entry.getKey().split("\\|", 2);

    String accountID = details[0];
    String description = details[1];

    String code = accountID.split("-")[0];

    String accountType =
        accountClassification.getClassification(code);

    int debit = entry.getValue()[0];
    int kredit = entry.getValue()[1];

    ledger.append(accountID).append("|")
          .append(accountType).append("|")
          .append(description).append("|")
          .append(debit).append("|")
          .append(kredit)
          .append(System.lineSeparator());
}
        Files.writeString(FILE_PATH, ledger.toString());
    }

    // Temporary testing method
    public static void main(String[] args) {

        try {
            generateLedger();

            System.out.println("General ledger generated!");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
