
package com.mycompany.main;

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

        StringBuilder ledger = new StringBuilder();

        ledger.append(
            "AccountID|AccountType|Description|Debit|Kredit"
        ).append(System.lineSeparator());

        for (transaksi data : transactions) {

            String accountID = data.getId();
            String code = accountID.split("-")[0];

            String accountType =
                accountClassification.getClassification(code);

            int debit = 0;
            int kredit = 0;

            if (data.getTipe().equalsIgnoreCase("Debit")) {
                debit = data.getJumlah();
            } else if (data.getTipe().equalsIgnoreCase("Kredit")) {
                kredit = data.getJumlah();
            }

            ledger.append(accountID).append("|")
                  .append(accountType).append("|")
                  .append(data.getDeskripsi()).append("|")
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
