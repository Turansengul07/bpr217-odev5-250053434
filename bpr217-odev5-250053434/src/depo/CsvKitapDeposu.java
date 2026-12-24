package depo;

import model.Kitap;
import model.OkumaOturumu;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvKitapDeposu implements KitapDeposu {
    private static final Path VERI_KLASORU = Path.of("veri");
    private static final Path KITAPLAR_DOSYASI = Path.of("veri", "kitaplar.csv");
    private static final Path OTURUMLAR_DOSYASI = Path.of("veri", "oturumlar.csv");

    private static final String KITAP_BASLIK = "kitapKodu;baslik;yazar;tur;sayfaSayisi;durum;puan";
    private static final String OTURUM_BASLIK = "kitapKodu;tarih;okunanSayfa";

    @Override
    public void kitaplariKaydet(List<Kitap> kitaplar) throws IOException {
        if (Files.notExists(VERI_KLASORU)) {
            Files.createDirectories(VERI_KLASORU);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(KITAPLAR_DOSYASI, StandardCharsets.UTF_8)) {
            writer.write(KITAP_BASLIK);
            writer.newLine();
            for (Kitap kitap : kitaplar) {
                writer.write(kitap.csvSatirinaCevir());
                writer.newLine();
            }
        }
    }

    @Override
    public List<Kitap> kitaplariYukle() throws IOException {
        List<Kitap> kitaplar = new ArrayList<>();
        if (Files.notExists(KITAPLAR_DOSYASI)) {
            return kitaplar;
        }

        int yuklenen = 0;
        int atlanan = 0;
        int satirNo = 0;

        try (BufferedReader reader = Files.newBufferedReader(KITAPLAR_DOSYASI, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satirNo++;
                if (satirNo == 1) {
                    continue; // başlık satırını atla
                }
                if (satir.isBlank()) {
                    continue;
                }
                try {
                    kitaplar.add(Kitap.csvSatirindanOlustur(satir));
                    yuklenen++;
                } catch (IllegalArgumentException e) {
                    atlanan++;
                    System.out.println("kitaplar.csv " + satirNo + ". satır atlandı: " + e.getMessage());
                }
            }
        }

        System.out.println("Kitaplar yüklendi: " + yuklenen + " satır yüklendi, " + atlanan + " satır atlandı.");
        return kitaplar;
    }

    @Override
    public void oturumlariKaydet(List<OkumaOturumu> oturumlar) throws IOException {
        if (Files.notExists(VERI_KLASORU)) {
            Files.createDirectories(VERI_KLASORU);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(OTURUMLAR_DOSYASI, StandardCharsets.UTF_8)) {
            writer.write(OTURUM_BASLIK);
            writer.newLine();
            for (OkumaOturumu oturum : oturumlar) {
                writer.write(oturum.csvSatirinaCevir());
                writer.newLine();
            }
        }
    }

    @Override
    public List<OkumaOturumu> oturumlariYukle() throws IOException {
        List<OkumaOturumu> oturumlar = new ArrayList<>();
        if (Files.notExists(OTURUMLAR_DOSYASI)) {
            return oturumlar;
        }

        int yuklenen = 0;
        int atlanan = 0;
        int satirNo = 0;

        try (BufferedReader reader = Files.newBufferedReader(OTURUMLAR_DOSYASI, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satirNo++;
                if (satirNo == 1) {
                    continue; // başlık satırını atla
                }
                if (satir.isBlank()) {
                    continue;
                }
                try {
                    oturumlar.add(OkumaOturumu.csvSatirindanOlustur(satir));
                    yuklenen++;
                } catch (IllegalArgumentException e) {
                    atlanan++;
                    System.out.println("oturumlar.csv " + satirNo + ". satır atlandı: " + e.getMessage());
                }
            }
        }

        System.out.println("Oturumlar yüklendi: " + yuklenen + " satır yüklendi, " + atlanan + " satır atlandı.");
        return oturumlar;
    }
}
