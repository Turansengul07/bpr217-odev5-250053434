package model;

import java.util.regex.Pattern;

public class Kitap {
    private static final Pattern KOD_DESENI = Pattern.compile("^KT-\\d{3}$");

    private final String kitapKodu;
    private String baslik;
    private String yazar;
    private Tur tur;
    private int sayfaSayisi;
    private OkumaDurumu durum;
    private int puan;

    // Yeni kitap eklerken kullanılan yapıcı
    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur, int sayfaSayisi) {
        this(kitapKodu, baslik, yazar, tur, sayfaSayisi, OkumaDurumu.OKUNACAK, 0);
    }

    // Dosyadan yüklerken kullanılan yapıcı
    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur, int sayfaSayisi, OkumaDurumu durum, int puan) {
        if (kitapKodu == null || !KOD_DESENI.matcher(kitapKodu.trim()).matches()) {
            throw new IllegalArgumentException("Geçersiz kitap kodu (ör. KT-007 olmalı): " + kitapKodu);
        }
        String temizBaslik = metinDogrula(baslik, "Başlık");
        String temizYazar = metinDogrula(yazar, "Yazar");
        if (tur == null) {
            throw new IllegalArgumentException("Tür boş olamaz.");
        }
        if (sayfaSayisi < 1 || sayfaSayisi > 3000) {
            throw new IllegalArgumentException("Sayfa sayısı 1 ile 3000 arasında olmalıdır: " + sayfaSayisi);
        }
        if (durum == null) {
            throw new IllegalArgumentException("Okuma durumu boş olamaz.");
        }
        if (puan < 0 || puan > 5) {
            throw new IllegalArgumentException("Puan 0 ile 5 arasında olmalıdır: " + puan);
        }
        if (puan > 0 && durum != OkumaDurumu.BITTI) {
            throw new IllegalArgumentException("Yalnızca durumu BITTI olan kitaplara 1-5 arası puan verilebilir.");
        }

        this.kitapKodu = kitapKodu.trim();
        this.baslik = temizBaslik;
        this.yazar = temizYazar;
        this.tur = tur;
        this.sayfaSayisi = sayfaSayisi;
        this.durum = durum;
        this.puan = puan;
    }

    private static String metinDogrula(String deger, String alanAdi) {
        if (deger == null || deger.trim().isBlank()) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz.");
        }
        String temiz = deger.trim();
        if (temiz.contains(";")) {
            throw new IllegalArgumentException(alanAdi + " içinde ';' karakteri bulunamaz.");
        }
        return temiz;
    }

    public String getKitapKodu() {
        return kitapKodu;
    }

    public String getBaslik() {
        return baslik;
    }

    public String getYazar() {
        return yazar;
    }

    public Tur getTur() {
        return tur;
    }

    public int getSayfaSayisi() {
        return sayfaSayisi;
    }

    public OkumaDurumu getDurum() {
        return durum;
    }

    public int getPuan() {
        return puan;
    }

    public void setDurum(OkumaDurumu durum) {
        if (durum == null) {
            throw new IllegalArgumentException("Durum boş olamaz.");
        }
        this.durum = durum;
    }

    public void setPuan(int puan) {
        if (this.durum != OkumaDurumu.BITTI) {
            throw new IllegalStateException("Puan yalnızca bitmiş kitaplara verilebilir.");
        }
        if (puan < 1 || puan > 5) {
            throw new IllegalArgumentException("Puan 1 ile 5 arasında olmalıdır.");
        }
        this.puan = puan;
    }

    public String csvSatirinaCevir() {
        return String.join(";",
                kitapKodu,
                baslik,
                yazar,
                tur.name(),
                String.valueOf(sayfaSayisi),
                durum.name(),
                String.valueOf(puan)
        );
    }

    public static Kitap csvSatirindanOlustur(String satir) {
        if (satir == null || satir.isBlank()) {
            throw new IllegalArgumentException("satır boş");
        }
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != 7) {
            throw new IllegalArgumentException("eksik veya fazla alan (7 alan bekleniyordu, bulunan: " + parcalar.length + ")");
        }

        String kod = parcalar[0].trim();
        String baslik = parcalar[1].trim();
        String yazar = parcalar[2].trim();

        Tur tur;
        try {
            tur = Tur.valueOf(parcalar[3].trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("bilinmeyen tür: " + parcalar[3].trim());
        }

        int sayfa;
        try {
            sayfa = Integer.parseInt(parcalar[4].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("sayfa sayısı sayı değil: " + parcalar[4].trim());
        }

        OkumaDurumu durum;
        try {
            durum = OkumaDurumu.valueOf(parcalar[5].trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("bilinmeyen durum: " + parcalar[5].trim());
        }

        int puan;
        try {
            puan = Integer.parseInt(parcalar[6].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("puan sayı değil: " + parcalar[6].trim());
        }

        return new Kitap(kod, baslik, yazar, tur, sayfa, durum, puan);
    }

    @Override
    public String toString() {
        String puanMetni = (puan == 0) ? "-" : puan + "/5";
        return String.format("%s | %-24s | %-22s | %-15s | %4d syf | %-8s | Puan: %s",
                kitapKodu, baslik, yazar, tur.getGorunenAd(), sayfaSayisi, durum.getGorunenAd(), puanMetni);
    }
}
