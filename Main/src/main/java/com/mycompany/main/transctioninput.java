/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.main;

import java.io.IOException;
/**
 *
 * @author Hype
 */
import java.util.ArrayList;
import java.util.Scanner;
public class transctioninput {
    public static ArrayList<transaksi> daftar =
            new ArrayList<>();

    static String bacaAngka(Scanner in, String pesan) {
    String input;
    while (true) {
        System.out.println(pesan);
        input = in.nextLine();
        if (input.matches("\\d+")) {    // digits only, at least one
            return input;
        }
        System.out.println("Hanya boleh angka, coba lagi.");
    }
}
 public static void tambahTransaksi(
            String idTetap,
            String idPelengkap,
            String desk,
            int nominal) {

        if (idTetap == null || !idTetap.matches("\\d+")
                || idPelengkap == null || !idPelengkap.matches("\\d+")) {
            throw new IllegalArgumentException("ID harus angka");
        }
        if (desk == null || desk.isBlank()) {
            throw new IllegalArgumentException("Deskripsi kosong");
        }
        if (nominal == 0) {
            throw new IllegalArgumentException("Nominal tidak boleh nol");
        }
        String tipe;
        int jumlah;

        if (nominal < 0) {
            tipe = "Kredit";
            jumlah = -nominal;

        } else if (nominal > 0) {
            tipe = "Debit";
            jumlah = nominal;

        } else {
            throw new IllegalArgumentException(
                "Nominal tidak boleh nol"
            );
        }

        transaksi data = new transaksi(
            idTetap + "-" + idPelengkap,
            desk,
            tipe,
            jumlah
        );

        daftar.add(data);

    try {
        transactionRepo.save(data);
    } catch (IOException e) {
        e.printStackTrace();
    }
    }
    public static void muatTransaksi() {
    try {
        transctioninput.daftar = transactionRepo.findAll();
        System.out.println("Transactions loaded: " +
            transctioninput.daftar.size());

    } catch (IOException e) {
        e.printStackTrace();
    }
}
    public static void main (String[] args){
       Scanner in = new Scanner(System.in);
       
       String lagi = "y";
       while (lagi.equalsIgnoreCase("y")) {
           
       System.out.println("Masukan Id");
       String idTetap = bacaAngka(in,"masukan Id Tetap");
       String idPelengkap =bacaAngka(in,"masukan Id Pelengkap");
       
       System.out.println("Masukan Deskripsi");
       String desk = in.nextLine();
       System.out.println("Masukan Nominal");
       int nominal = in.nextInt();
       in.nextLine();
       
       tambahTransaksi(
    idTetap,
    idPelengkap,
    desk,
    nominal
);
       System.out.println();
       System.out.println("tambah data?(y/n)");
       lagi=in.nextLine();
       }
      for (transaksi x : daftar) {
            System.out.println(x.getId() + " | " + x.getDeskripsi()
                    + " | " + x.getTipe() + " " + x.getJumlah());
        }
}
}
