package servis;

import model.Kitap;
import model.OkumaDurumu;
import model.OkumaOturumu;
import model.Tur;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public class Kitaplik {
    private final List<Kitap> kitaplar;
    private final List<OkumaOturumu> oturumlar;

    public Kitaplik(List<Kitap> kitaplar, List<OkumaOturumu> oturumlar) {
        this.kitaplar = new ArrayList<>(kitaplar);
        this.oturumlar = new ArrayList<>(oturumlar);
    }

    public List<Kitap> getKitaplar() {
        return new ArrayList<>(kitaplar);
    }

    public List<OkumaOturumu> getOturumlar() {
        return new ArrayList<>(oturumlar);
    }

    public Kitap kitapBul(String kitapKodu) {
        if (kitapKodu == null) {
            return null;
        }
        String aranan = kitapKodu.trim();
        for (Kitap kitap : kitaplar) {
            if (kitap.getKitapKodu().equals(aranan)) {
                return kitap;
            }
        }
        return null;
    }

    public void kitapEkle(Kitap kitap) {
        if (kitap == null) {
            throw new IllegalArgumentException("Kitap boş olamaz.");
        }
        if (kitapBul(kitap.getKitapKodu()) != null) {
            throw new IllegalArgumentException("Bu kitap kodu zaten kayıtlı: " + kitap.getKitapKodu());
        }
        kitaplar.add(kitap);
    }

    public List<Kitap> filtrele(Predicate<Kitap> kosul) {
        List<Kitap> sonuc = new ArrayList<>();
        for (Kitap kitap : kitaplar) {
            if (kosul.test(kitap)) {
                sonuc.add(kitap);
            }
        }
        return sonuc;
    }

    public List<Kitap> sirala(Comparator<Kitap> siralama) {
        List<Kitap> kopya = new ArrayList<>(kitaplar);
        kopya.sort(siralama);
        return kopya;
    }

    public void oturumEkle(String kitapKodu, LocalDate tarih, int okunanSayfa) {
        Kitap kitap = kitapBul(kitapKodu);
        if (kitap == null) {
            throw new IllegalArgumentException("Kitap bulunamadı: " + kitapKodu);
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa sayısı 0'dan büyük olmalıdır.");
        }
        if (kitap.getDurum() == OkumaDurumu.BITTI) {
            throw new IllegalArgumentException("Durumu BITTI olan kitaba yeni oturum eklenemez: " + kitap.getBaslik());
        }

        int mevcutOkunan = 0;
        for (OkumaOturumu oturum : oturumlar) {
            if (oturum.kitapKodu().equals(kitap.getKitapKodu())) {
                mevcutOkunan += oturum.okunanSayfa();
            }
        }

        int yeniToplam = mevcutOkunan + okunanSayfa;
        if (yeniToplam > kitap.getSayfaSayisi()) {
            throw new IllegalArgumentException("Toplam okunan sayfa (" + yeniToplam
                    + ") kitabın sayfa sayısını (" + kitap.getSayfaSayisi() + ") aşamaz.");
        }

        OkumaOturumu yeniOturum = new OkumaOturumu(kitap.getKitapKodu(), tarih, okunanSayfa);
        oturumlar.add(yeniOturum);

        if (kitap.getDurum() == OkumaDurumu.OKUNACAK) {
            kitap.setDurum(OkumaDurumu.OKUNUYOR);
        }
        if (yeniToplam == kitap.getSayfaSayisi()) {
            kitap.setDurum(OkumaDurumu.BITTI);
        }
    }

    public boolean kitapSil(String kitapKodu) {
        String aranan = kitapKodu.trim();
        boolean silindi = kitaplar.removeIf(kitap -> kitap.getKitapKodu().equals(aranan));
        if (silindi) {
            oturumlar.removeIf(oturum -> oturum.kitapKodu().equals(aranan));
        }
        return silindi;
    }

    public Map<Tur, Integer> turBazindaOkunanSayfa() {
        Map<Tur, Integer> sonuc = new EnumMap<>(Tur.class);
        for (OkumaOturumu oturum : oturumlar) {
            Kitap kitap = kitapBul(oturum.kitapKodu());
            if (kitap != null) {
                sonuc.merge(kitap.getTur(), oturum.okunanSayfa(), Integer::sum);
            }
        }
        return sonuc;
    }

    public Map<String, List<OkumaOturumu>> kitapBazindaOturumlar() {
        Map<String, List<OkumaOturumu>> gruplar = new HashMap<>();
        for (OkumaOturumu oturum : oturumlar) {
            gruplar.computeIfAbsent(oturum.kitapKodu(), kod -> new ArrayList<>()).add(oturum);
        }
        return gruplar;
    }

    public void puanVer(String kitapKodu, int puan) {
        Kitap kitap = kitapBul(kitapKodu);
        if (kitap == null) {
            throw new IllegalArgumentException("Kitap bulunamadı: " + kitapKodu);
        }
        if (kitap.getDurum() != OkumaDurumu.BITTI) {
            throw new IllegalStateException("Yalnızca bitmiş kitaplara puan verilebilir.");
        }
        if (puan < 1 || puan > 5) {
            throw new IllegalStateException("Puan 1 ile 5 arasında olmalıdır.");
        }
        kitap.setPuan(puan);
    }
}
