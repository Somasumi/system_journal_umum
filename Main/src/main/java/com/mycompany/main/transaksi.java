/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.main;

/**
 *
 * @author Hype
 */
public class transaksi {
    private String id;
    private String desk;
    private String tipe;
    private int jumlah;
    
    public transaksi(String id, String desk,String tipe,int jumlah){
        this.id=id;
        this.desk=desk;
        this.tipe=tipe;
        this.jumlah=jumlah;
    }
    public String getId() { return id; }
    public String getDeskripsi() { return desk; }
    public String getTipe() { return tipe; }
    public int getJumlah() { return jumlah; }
}
