import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import javax.swing.JTextArea;
import org.json.JSONObject;

public class PenghitungUmurHelper {

    // 🔹 Hitung umur detail
    public String hitungUmurDetail(LocalDate lahir, LocalDate sekarang) {
        var period = java.time.Period.between(lahir, sekarang);
        return period.getYears() + " tahun, " + period.getMonths() + " bulan, " + period.getDays() + " hari";
    }

    // 🔹 Hitung hari ulang tahun berikutnya
    public LocalDate hariUlangTahunBerikutnya(LocalDate lahir, LocalDate sekarang) {
        LocalDate ulangTahunBerikutnya = lahir.withYear(sekarang.getYear());
        if (!ulangTahunBerikutnya.isAfter(sekarang)) {
            ulangTahunBerikutnya = ulangTahunBerikutnya.plusYears(1);
        }
        return ulangTahunBerikutnya;
    }

    // 🔹 Terjemahkan nama hari ke Bahasa Indonesia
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

    // 🔹 Ambil daftar peristiwa penting dari internet
    public String getPeristiwaBarisPerBaris(LocalDate tanggal, JTextArea area, java.util.function.Supplier<Boolean> stopFetching) {
        StringBuilder hasil = new StringBuilder();

        try {
            // Format tanggal MM/dd untuk API
            String urlString = "https://history.muffinlabs.com/date/" + tanggal.getMonthValue() + "/" + tanggal.getDayOfMonth();
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                if (stopFetching.get()) return "";
                response.append(line);
            }
            reader.close();

            String data = response.toString();

            // Pisahkan bagian teks dari JSON
            String[] parts = data.split("\"text\":\"");
            for (int i = 1; i < Math.min(parts.length, 8); i++) {
                if (stopFetching.get()) return "";

                // Ambil teks peristiwa
                String peristiwa = parts[i].split("\",\"")[0];

                // 🔹 Terjemahkan ke Bahasa Indonesia
                String peristiwaIndo = translateToIndonesian(peristiwa);

                hasil.append("• ").append(peristiwaIndo).append("\n");

                // Tampilkan secara bertahap di TextArea
                javax.swing.SwingUtilities.invokeLater(() -> {
                    area.append("• " + peristiwaIndo + "\n");
                });

                Thread.sleep(300); // jeda agar muncul satu per satu
            }

        } catch (Exception e) {
            hasil.append("Gagal mengambil data peristiwa: ").append(e.getMessage()).append("\n");
        }

        return hasil.toString();
    }

    // 🔹 Menerjemahkan teks peristiwa ke Bahasa Indonesia menggunakan API Lingva.ml
    private String translateToIndonesian(String text) {
        try {
            // Gunakan API Lingva.ml (open-source Google Translate)
            String urlString = "https://lingva.ml/api/v1/en/id/" + text.replace(" ", "%20");
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                throw new Exception("HTTP response code: " + responseCode);
            }

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"));
            StringBuilder content = new StringBuilder();
            String inputLine;

            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }

            in.close();
            conn.disconnect();

            JSONObject json = new JSONObject(content.toString());
            return json.getString("translation");

        } catch (Exception e) {
            return text + " (Gagal diterjemahkan)";
        }
    }
}
