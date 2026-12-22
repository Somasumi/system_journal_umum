/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.main;

public class accountClassification {

    public static String getClassification(String code) {

        switch (code) {
            case "1":
                return "Asset";

            case "2":
                return "Liability";

            case "3":
                return "Equity";

            case "4":
                return "Revenue";

            case "5":
                return "Expense";

            default:
                return "Unknown";
        }
    }

    public static String getNormalBalance(String code) {

        switch (code) {
            case "1":
            case "5":
                return "Debit";

            case "2":
            case "3":
            case "4":
                return "Kredit";

            default:
                return "Unknown";
        }
    }
}