package model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public record OkumaOturumu(String kitapKodu, LocalDate tarih, int okunanSayfa) {
    private static final Pattern KOD_DESENI = Pattern.compile("^KT-\\d{3}$");

    public OkumaOturumu {
        if (kitapKodu == null || !KOD_DESENI.matcher(kitapKodu.trim()).matches()) {
            throw new IllegalArgumentException("Geçersiz kitap kodu: " + kitapKodu);
        }
        if (tarih == null) {
            throw new IllegalArgumentException("Tarih boş olamaz.");
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa sayısı pozitif olmalıdır: " + okunanSayfa);
        }
        kitapKodu = kitapKodu.trim();
    }

    public String csvSatirinaCevir() {
        return kitapKodu + ";" + tarih + ";" + okunanSayfa;
    }

    public static OkumaOturumu csvSatirindanOlustur(String satir) {
        if (satir == null || satir.isBlank()) {
            throw new IllegalArgumentException("satır boş");
        }
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != 3) {
            throw new IllegalArgumentException("eksik veya fazla alan (3 alan bekleniyordu)");
        }

        String kod = parcalar[0].trim();

        LocalDate tarih;
        try {
            tarih = LocalDate.parse(parcalar[1].trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("geçersiz tarih biçimi (yyyy-aa-gg olmalı): " + parcalar[1].trim());
        }

        int sayfa;
        try {
            sayfa = Integer.parseInt(parcalar[2].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("okunan sayfa sayı değil: " + parcalar[2].trim());
        }

        return new OkumaOturumu(kod, tarih, sayfa);
    }
}
