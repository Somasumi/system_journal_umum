
package com.mycompany.main;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.io.IOException;

public class transactionRepo {

    private static final Path FILE_PATH =
        Path.of("data", "transactions.txt");


    // 1. SAVE TRANSACTION
    public static void save(transaksi data) throws IOException {

        String line =
            data.getId() + "|" +
            data.getDeskripsi() + "|" +
            data.getTipe() + "|" +
            data.getJumlah() +
            System.lineSeparator();

        Files.createDirectories(FILE_PATH.getParent());

        Files.writeString(
            FILE_PATH,
            line,
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
        );
    }


    // 2. FIND ALL TRANSACTIONS
    public static ArrayList<transaksi> findAll() throws IOException {

        ArrayList<transaksi> daftar = new ArrayList<>();

        System.out.println("Working directory: " +
    System.getProperty("user.dir"));

System.out.println("Looking for file: " +
    FILE_PATH.toAbsolutePath());

        if (!Files.exists(FILE_PATH)) {
            return daftar;
        }

        for (String line : Files.readAllLines(FILE_PATH)) {

            String[] data = line.split("\\|");

            transaksi item = new transaksi(
                data[0],
                data[1],
                data[2],
                Integer.parseInt(data[3])
            );

            daftar.add(item);
        }

        return daftar;
    }


    // 3. FIND DEBIT TRANSACTIONS
    public static ArrayList<transaksi> findDebit() throws IOException {

        ArrayList<transaksi> debitList = new ArrayList<>();

        if (!Files.exists(FILE_PATH)) {
            return debitList;
        }

        for (String line : Files.readAllLines(FILE_PATH)) {

            String[] data = line.split("\\|");

            if (data[2].equalsIgnoreCase("Debit")) {

                transaksi item = new transaksi(
                    data[0],
                    data[1],
                    data[2],
                    Integer.parseInt(data[3])
                );

                debitList.add(item);
            }
        }

        return debitList;
    }


    // 4. FIND KREDIT TRANSACTIONS
    public static ArrayList<transaksi> findKredit() throws IOException {

        ArrayList<transaksi> kreditList = new ArrayList<>();

        if (!Files.exists(FILE_PATH)) {
            return kreditList;
        }

        for (String line : Files.readAllLines(FILE_PATH)) {

            String[] data = line.split("\\|");

            if (data[2].equalsIgnoreCase("Kredit")) {

                transaksi item = new transaksi(
                    data[0],
                    data[1],
                    data[2],
                    Integer.parseInt(data[3])
                );

                kreditList.add(item);
            }
        }

        return kreditList;
    }


    // 5. TESTING
    public static void main(String[] args) {

        try {

            System.out.println("=== ALL TRANSACTIONS ===");

            for (transaksi data : findAll()) {
                System.out.println(
                    data.getId() + " | " +
                    data.getDeskripsi() + " | " +
                    data.getTipe() + " | " +
                    data.getJumlah()
                );
            }

            System.out.println("\n=== DEBIT ===");

            for (transaksi data : findDebit()) {
                System.out.println(
                    data.getId() + " | " +
                    data.getDeskripsi() + " | " +
                    data.getJumlah()
                );
            }

            System.out.println("\n=== KREDIT ===");

            for (transaksi data : findKredit()) {
                System.out.println(
                    data.getId() + " | " +
                    data.getDeskripsi() + " | " +
                    data.getJumlah()
                );
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
