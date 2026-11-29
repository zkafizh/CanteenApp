package com.example.canteenapp;

import java.util.Locale;

public final class Money {

    private Money() {
    }

    public static String rupiah(double amount) {
        return String.format(Locale.getDefault(), "Rp %,.0f", amount);
    }
}
