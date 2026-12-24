import depo.CsvKitapDeposu;
import depo.KitapDeposu;
import model.Kitap;
import model.OkumaDurumu;
import model.OkumaOturumu;
import model.Tur;
import servis.Kitaplik;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("BPR217 Ödev 5 | Turan Şengül | 250053434");

        KitapDeposu depo = new CsvKitapDeposu();
        Kitaplik kitaplik = verileriYukle(depo);

        boolean devam = true;
        while (devam) {
            menuyuYazdir();
            String secim = SCANNER.nextLine().trim();

            switch (secim) {
                case "1" -> kitapEkleMenusu(kitaplik);
                case "2" -> kitaplariListeleMenusu(kitaplik);
                case "3" -> kitaplariFiltreleMenusu(kitaplik);
                case "4" -> oturumEkleMenusu(kitaplik);
                case "5" -> puanVerMenusu(kitaplik);
                case "6" -> istatistikleriGoster(kitaplik);
                case "7" -> kitapSilMenusu(kitaplik);
                case "8" -> verileriKaydet(depo, kitaplik);
                case "0" -> {
                    verileriKaydet(depo, kitaplik);
                    System.out.println("Programdan çıkılıyor. İyi okumalar!");
                    devam = false;
                }
                default -> System.out.println("Geçersiz seçim! Lütfen 0-8 arasında bir değer girin.");
            }
        }
    }

    private static Kitaplik verileriYukle(KitapDeposu depo) {
        try {
            List<Kitap> kitaplar = depo.kitaplariYukle();
            List<OkumaOturumu> oturumlar = depo.oturumlariYukle();
            return new Kitaplik(kitaplar, oturumlar);
        } catch (IOException e) {
            System.out.println("Veriler yüklenirken hata oluştu: " + e.getMessage());
            return new Kitaplik(List.of(), List.of());
        }
    }

    private static void verileriKaydet(KitapDeposu depo, Kitaplik kitaplik) {
        try {
            depo.kitaplariKaydet(kitaplik.getKitaplar());
            depo.oturumlariKaydet(kitaplik.getOturumlar());
            System.out.println("Veriler başarıyla kaydedildi.");
        } catch (IOException e) {
            System.out.println("Kaydetme sırasında hata oluştu: " + e.getMessage());
        }
    }

    private static void menuyuYazdir() {
        System.out.println("\n--- Okuma Günlüğü ---");
        System.out.println("1) Kitap ekle");
        System.out.println("2) Kitapları listele");
        System.out.println("3) Kitapları filtrele");
        System.out.println("4) Okuma oturumu ekle");
        System.out.println("5) Puan ver");
        System.out.println("6) İstatistikler");
        System.out.println("7) Kitap sil");
        System.out.println("8) Kaydet");
        System.out.println("0) Kaydet ve çık");
        System.out.print("Seçiminiz: ");
    }

    private static void kitapEkleMenusu(Kitaplik kitaplik) {
        try {
            System.out.print("Kitap kodu (ör. KT-007): ");
            String kod = SCANNER.nextLine().trim();

            System.out.print("Başlık: ");
            String baslik = SCANNER.nextLine();

            System.out.print("Yazar: ");
            String yazar = SCANNER.nextLine();

            Tur tur = turSec();

            System.out.print("Sayfa sayısı (1-3000): ");
            int sayfaSayisi = Integer.parseInt(SCANNER.nextLine().trim());

            Kitap yeniKitap = new Kitap(kod, baslik, yazar, tur, sayfaSayisi);
            kitaplik.kitapEkle(yeniKitap);
            System.out.println("Kitap eklendi: " + yeniKitap);
        } catch (NumberFormatException e) {
            System.out.println("Hata: Sayfa sayısı tam sayı olmalıdır.");
        } catch (IllegalArgumentException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    private static Tur turSec() {
        Tur[] turler = Tur.values();
        System.out.println("Tür seçin:");
        for (int i = 0; i < turler.length; i++) {
            System.out.println((i + 1) + ") " + turler[i].getGorunenAd());
        }
        System.out.print("Tür no: ");
        int secim = Integer.parseInt(SCANNER.nextLine().trim());
        if (secim < 1 || secim > turler.length) {
            throw new IllegalArgumentException("Geçersiz tür numarası.");
        }
        return turler[secim - 1];
    }

    private static void kitaplariListeleMenusu(Kitaplik kitaplik) {
        System.out.println("Sıralama seçin:");
        System.out.println("1) Başlığa göre");
        System.out.println("2) Önce türe, sonra başlığa göre");
        System.out.println("3) Sayfa sayısına göre (büyükten küçüğe)");
        System.out.print("Seçiminiz: ");
        String secim = SCANNER.nextLine().trim();

        List<Kitap> sirali;
        switch (secim) {
            case "1" -> sirali = kitaplik.sirala(Comparator.comparing(Kitap::getBaslik, String.CASE_INSENSITIVE_ORDER));
            case "2" -> sirali = kitaplik.sirala(
                    Comparator.comparing(Kitap::getTur)
                            .thenComparing(Kitap::getBaslik, String.CASE_INSENSITIVE_ORDER)
            );
            case "3" -> sirali = kitaplik.sirala(Comparator.comparingInt(Kitap::getSayfaSayisi).reversed());
            default -> {
                System.out.println("Geçersiz sıralama seçimi.");
                return;
            }
        }

        if (sirali.isEmpty()) {
            System.out.println("Listelenecek kitap yok.");
        } else {
            sirali.forEach(kitap -> System.out.println(kitap));
        }
    }

    private static void kitaplariFiltreleMenusu(Kitaplik kitaplik) {
        System.out.println("Filtre seçin:");
        System.out.println("1) Biten kitaplar");
        System.out.println("2) 300 sayfadan uzun kitaplar");
        System.out.println("3) Seçilen türdeki kitaplar");
        System.out.println("4) Yazar adına göre ara");
        System.out.print("Seçiminiz: ");
        String secim = SCANNER.nextLine().trim();

        List<Kitap> sonuc;
        try {
            switch (secim) {
                case "1" -> sonuc = kitaplik.filtrele(kitap -> kitap.getDurum() == OkumaDurumu.BITTI);
                case "2" -> sonuc = kitaplik.filtrele(kitap -> kitap.getSayfaSayisi() > 300);
                case "3" -> {
                    Tur secilenTur = turSec();
                    sonuc = kitaplik.filtrele(kitap -> kitap.getTur() == secilenTur);
                }
                case "4" -> {
                    System.out.print("Yazar adında aranacak metin: ");
                    String aranan = SCANNER.nextLine().trim().toLowerCase(Locale.forLanguageTag("tr"));
                    sonuc = kitaplik.filtrele(kitap -> kitap.getYazar().toLowerCase(Locale.forLanguageTag("tr")).contains(aranan));
                }
                default -> {
                    System.out.println("Geçersiz filtre seçimi.");
                    return;
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Hata: Geçerli bir sayı giriniz.");
            return;
        } catch (IllegalArgumentException e) {
            System.out.println("Hata: " + e.getMessage());
            return;
        }

        if (sonuc.isEmpty()) {
            System.out.println("Filtreye uyan kitap bulunamadı.");
        } else {
            sonuc.forEach(System.out::println);
        }
    }

    private static void oturumEkleMenusu(Kitaplik kitaplik) {
        try {
            System.out.print("Kitap kodu: ");
            String kod = SCANNER.nextLine().trim();

            System.out.print("Tarih (yyyy-aa-gg, bugün için boş bırakın): ");
            String tarihMetni = SCANNER.nextLine().trim();
            LocalDate tarih = tarihMetni.isBlank() ? LocalDate.now() : LocalDate.parse(tarihMetni);

            System.out.print("Okunan sayfa sayısı: ");
            int okunanSayfa = Integer.parseInt(SCANNER.nextLine().trim());

            kitaplik.oturumEkle(kod, tarih, okunanSayfa);
            Kitap kitap = kitaplik.kitapBul(kod);
            System.out.println("Oturum eklendi. Güncel durum: " + kitap.getDurum().getGorunenAd());
        } catch (DateTimeParseException e) {
            System.out.println("Hata: Tarih yyyy-aa-gg biçiminde olmalıdır (ör. 2026-12-14).");
        } catch (NumberFormatException e) {
            System.out.println("Hata: Okunan sayfa sayısı tam sayı olmalıdır.");
        } catch (IllegalArgumentException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    private static void puanVerMenusu(Kitaplik kitaplik) {
        try {
            System.out.print("Kitap kodu: ");
            String kod = SCANNER.nextLine().trim();

            System.out.print("Puan (1-5): ");
            int puan = Integer.parseInt(SCANNER.nextLine().trim());

            kitaplik.puanVer(kod, puan);
            System.out.println("Puan kaydedildi.");
        } catch (NumberFormatException e) {
            System.out.println("Hata: Puan 1 ile 5 arasında bir tam sayı olmalıdır.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    private static void kitapSilMenusu(Kitaplik kitaplik) {
        System.out.print("Silinecek kitap kodu: ");
        String kod = SCANNER.nextLine().trim();
        if (kitaplik.kitapSil(kod)) {
            System.out.println("Kitap ve ilgili okuma oturumları silindi: " + kod);
        } else {
            System.out.println("Bu kodla kayıtlı kitap bulunamadı: " + kod);
        }
    }

    private static void istatistikleriGoster(Kitaplik kitaplik) {
        List<Kitap> kitaplar = kitaplik.getKitaplar();
        System.out.println("\n--- İstatistikler ---");
        System.out.println("Toplam kitap sayısı: " + kitaplar.size());

        Map<OkumaDurumu, Integer> durumSayilari = new EnumMap<>(OkumaDurumu.class);
        for (OkumaDurumu durum : OkumaDurumu.values()) {
            durumSayilari.put(durum, 0);
        }
        int puanToplam = 0;
        int puanliKitapSayisi = 0;

        for (Kitap kitap : kitaplar) {
            durumSayilari.merge(kitap.getDurum(), 1, Integer::sum);
            if (kitap.getDurum() == OkumaDurumu.BITTI && kitap.getPuan() > 0) {
                puanToplam += kitap.getPuan();
                puanliKitapSayisi++;
            }
        }

        System.out.println("Duruma göre kitap sayıları:");
        durumSayilari.forEach((durum, adet) -> System.out.println("  " + durum.getGorunenAd() + ": " + adet));

        Map<Tur, Integer> turSayfalari = kitaplik.turBazindaOkunanSayfa();
        System.out.println("Tür bazında okunan sayfa:");
        if (turSayfalari.isEmpty()) {
            System.out.println("  Henüz okuma oturumu kaydı yok.");
        } else {
            turSayfalari.forEach((tur, sayfa) -> System.out.println("  " + tur.getGorunenAd() + ": " + sayfa + " sayfa"));
        }

        Map<String, List<OkumaOturumu>> kitapOturumlari = kitaplik.kitapBazindaOturumlar();
        if (kitapOturumlari.isEmpty()) {
            System.out.println("En çok sayfa okunan kitap: Henüz okuma oturumu yok.");
        } else {
            String enCokKod = null;
            int enCokSayfa = -1;
            for (Map.Entry<String, List<OkumaOturumu>> giris : kitapOturumlari.entrySet()) {
                int toplam = 0;
                for (OkumaOturumu oturum : giris.getValue()) {
                    toplam += oturum.okunanSayfa();
                }
                if (toplam > enCokSayfa) {
                    enCokSayfa = toplam;
                    enCokKod = giris.getKey();
                }
            }
            Kitap enCokKitap = kitaplik.kitapBul(enCokKod);
            String ad = (enCokKitap != null) ? enCokKitap.getBaslik() : enCokKod;
            System.out.println("En çok sayfa okunan kitap: " + ad + " (" + enCokSayfa + " sayfa)");
        }

        if (puanliKitapSayisi == 0) {
            System.out.println("Ortalama puan: Henüz puanlanmış bitmiş kitap yok.");
        } else {
            double ortalama = (double) puanToplam / puanliKitapSayisi;
            System.out.printf("Puan verilmiş bitmiş kitapların ortalama puanı: %.2f (%d kitap)%n", ortalama, puanliKitapSayisi);
        }
    }
}
