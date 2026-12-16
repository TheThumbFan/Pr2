package org.example;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    private String date;        // формат dd-MM-yyyy
    private double amount;      // додатне — дохід, від'ємне — витрата
    private String description; // категорія / призначення
}
