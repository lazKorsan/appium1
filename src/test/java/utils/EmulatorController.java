package utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class EmulatorController {

    private static Process emulatorProcess;

    /**
     * Emülatörü başlatır (offline sorununu çözecek şekilde)
     */
    public static void startEmulator() {
        String avdName = "Pixel_7_Pro";
        String androidHome = System.getProperty("android.home", System.getenv("ANDROID_HOME"));

        if (androidHome == null) {
            System.err.println("Hata: ANDROID_HOME veya 'android.home' ayarlanmamış.");
            return;
        }

        List<String> command = new ArrayList<>();
        command.add(androidHome + "/emulator/emulator");
        command.add("-avd");
        command.add(avdName);
        command.add("-no-audio");
        command.add("-no-boot-anim");
        command.add("-writable-system");
        command.add("-grpc");  // GRPC portunu aç
        command.add("8554");
        command.add("-no-snapshot-load"); // Snapshot loading'i devre dışı bırak
        command.add("-delay-adb"); // ADB bağlantısını geciktir

        System.out.println("'" + avdName + "' emülatörü başlatılıyor...");
        System.out.println("Komut: " + String.join(" ", command));

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);

        try {
            emulatorProcess = pb.start();
            System.out.println("Emülatör başlatma komutu gönderildi.");

            // Emülatör çıktısını oku
            new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(emulatorProcess.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        System.out.println("EMÜLATÖR: " + line);
                        if (line.contains("boot completed")) {
                            System.out.println("!!! EMÜLATÖR BOOT TAMAMLANDI !!!");
                        }
                    }
                } catch (IOException e) {
                    System.err.println("Emülatör çıktısı okunurken hata: " + e.getMessage());
                }
            }).start();

        } catch (IOException e) {
            System.err.println("Emülatör başlatılırken bir hata oluştu: " + e.getMessage());
        }
    }

    /**
     * Emülatörün online duruma gelmesini bekler
     */
    public static boolean waitForEmulatorOnline(int timeoutSeconds) throws InterruptedException {
        System.out.println("Emülatörün online olması bekleniyor...");

        long endTime = System.currentTimeMillis() + (timeoutSeconds * 1000);

        while (System.currentTimeMillis() < endTime) {
            if (isEmulatorOnline()) {
                System.out.println("Emülatör online duruma geldi!");

                // Ek bekleme: ADB'nin tam hazır olması için
                Thread.sleep(10000);
                return true;
            }

            System.out.println("Emülatör hala offline, 5 saniye bekleniyor...");
            Thread.sleep(5000);
        }

        System.out.println("Emülatör " + timeoutSeconds + " saniye içinde online olmadı!");
        return false;
    }

    /**
     * Emülatörün online (device) durumda olup olmadığını kontrol eder
     */
    public static boolean isEmulatorOnline() {
        try {
            ProcessBuilder pb = new ProcessBuilder("adb", "devices");
            Process process = pb.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;

            while ((line = reader.readLine()) != null) {
                System.out.println("ADB Devices: " + line);
                if (line.contains("emulator") && line.contains("device")) {
                    System.out.println("Emülatör online durumda!");
                    return true;
                }
            }
        } catch (IOException e) {
            System.err.println("ADB kontrolü sırasında hata: " + e.getMessage());
        }
        return false;
    }

    /**
     * Emülatörün çalışıp çalışmadığını kontrol eder
     */
    public static boolean isEmulatorRunning() {
        try {
            ProcessBuilder pb = new ProcessBuilder("adb", "devices");
            Process process = pb.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("emulator")) {
                    System.out.println("Emülatör listeleniyor: " + line);
                    return true;
                }
            }
        } catch (IOException e) {
            System.err.println("ADB kontrolü sırasında hata: " + e.getMessage());
        }
        System.out.println("Emülatör çalışmıyor veya listelenmiyor.");
        return false;
    }

    /**
     * ADB bağlantısını resetler
     */
    public static void resetAdbConnection() {
        System.out.println("ADB bağlantısı resetleniyor...");
        try {
            // ADB reconnect
            ProcessBuilder pb1 = new ProcessBuilder("adb", "reconnect");
            Process p1 = pb1.start();
            p1.waitFor();

            Thread.sleep(3000);

            // ADB reconnect offline (eğer offline durumdaysa)
            ProcessBuilder pb2 = new ProcessBuilder("adb", "reconnect", "offline");
            Process p2 = pb2.start();
            p2.waitFor();

            Thread.sleep(3000);

            // ADB devices'ı göster
            ProcessBuilder pb3 = new ProcessBuilder("adb", "devices");
            Process p3 = pb3.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(p3.getInputStream()));
            String line;
            System.out.println("=== Güncel ADB Durumu ===");
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
            System.out.println("=== ADB Durumu Sonu ===");

        } catch (IOException | InterruptedException e) {
            System.err.println("ADB reset sırasında hata: " + e.getMessage());
        }
    }

    /**
     * Emülatörü durdurur
     */
    public static void stopEmulator() {
        try {
            System.out.println("Emülatör kapatılıyor...");
            new ProcessBuilder("adb", "emu", "kill").start();
            Thread.sleep(5000);

            if (emulatorProcess != null) {
                emulatorProcess.destroy();
                emulatorProcess = null;
            }
            System.out.println("Emülatör kapatma komutu gönderildi.");
        } catch (IOException | InterruptedException e) {
            System.err.println("Emülatör kapatılırken bir hata oluştu.");
            e.printStackTrace();
        }
    }
}