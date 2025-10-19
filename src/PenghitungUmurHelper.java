import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import javax.swing.JTextArea;

public class PenghitungUmurHelper {

    // 🔹 Hitung umur detail (tahun, bulan, hari)
    public String hitungUmurDetail(LocalDate lahir, LocalDate sekarang) {
        var period = java.time.Period.between(lahir, sekarang);
        return period.getYears() + " tahun, " + period.getMonths() + " bulan, " + period.getDays() + " hari";
    }

    // 🔹 Hitung tanggal ulang tahun berikutnya
    public LocalDate hariUlangTahunBerikutnya(LocalDate lahir, LocalDate sekarang) {
        LocalDate ulangTahunBerikutnya = lahir.withYear(sekarang.getYear());
        if (!ulangTahunBerikutnya.isAfter(sekarang)) {
            ulangTahunBerikutnya = ulangTahunBerikutnya.plusYears(1);
        }
        return ulangTahunBerikutnya;
    }

    // 🔹 Ubah nama hari ke Bahasa Indonesia
    public String getDayOfWeekInIndonesian(LocalDate date) {
        switch (date.getDayOfWeek()) {
            case MONDAY: return "Senin";
            case TUESDAY: return "Selasa";
            case WEDNESDAY: return "Rabu";
            case THURSDAY: return "Kamis";
            case FRIDAY: return "Jumat";
            case SATURDAY: return "Sabtu";
            case SUNDAY: return "Minggu";
            default: return "";
        }
    }

    // 🔹 Ambil peristiwa penting dari Wikipedia API secara asinkron
    public String getPeristiwaBarisPerBaris(LocalDate tanggal, JTextArea area, java.util.function.Supplier<Boolean> stopFetching) {
        StringBuilder hasil = new StringBuilder();
        try {
            // API Wikipedia yang masih aktif (format JSON)
            String urlString = "https://en.wikipedia.org/api/rest_v1/feed/onthisday/events/"
                    + tanggal.getMonthValue() + "/" + tanggal.getDayOfMonth();

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                if (stopFetching.get()) return ""; // hentikan jika user ganti tanggal
                response.append(line);
            }
            reader.close();

            // Ambil teks dari JSON (tanpa library tambahan)
            String data = response.toString();
            String[] parts = data.split("\"text\":\"");
            int batas = Math.min(parts.length, 8); // ambil maksimal 7 peristiwa

            for (int i = 1; i < batas; i++) {
                if (stopFetching.get()) return "";
                String peristiwa = parts[i].split("\",\"")[0]
                        .replace("\\u2013", "–")
                        .replace("\\u2014", "—")
                        .replace("\\u2019", "'")
                        .replace("\\\"", "\"");

                hasil.append("• ").append(peristiwa).append("\n");

                javax.swing.SwingUtilities.invokeLater(() ->
                    area.append("• " + peristiwa + "\n")
                );

                Thread.sleep(300); // biar muncul perlahan
            }

            if (batas <= 1) {
                hasil.append("Tidak ada peristiwa yang ditemukan untuk tanggal ini.\n");
                javax.swing.SwingUtilities.invokeLater(() ->
                    area.append("Tidak ada peristiwa yang ditemukan.\n")
                );
            }

        } catch (Exception e) {
            hasil.append("Gagal mengambil data peristiwa: ").append(e.getMessage()).append("\n");
            javax.swing.SwingUtilities.invokeLater(() ->
                area.append("Gagal mengambil data peristiwa.\n")
            );
        }

        return hasil.toString();
    }
}
