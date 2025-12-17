package stepDefinitions;

import io.cucumber.java.en.When;
import utils.AppiumServerController;
import utils.EmulatorController;

import java.io.IOException;

import static utilities.Driver.getAppiumDriver;

public class BackgroundSteps {

    @When("Kullanici {string} uygulamasini acar")
    public void kullaniciUygulamasiniAcar(String appName) throws InterruptedException, IOException {
        System.out.println("=== '" + appName + "' UYGULAMASI AÇILIYOR ===");

        // 0. Önce ADB'yi temizle
        System.out.println("0. ADB bağlantısı temizleniyor...");
        EmulatorController.resetAdbConnection();

        // 1. Emülatörü kontrol et ve başlat
        if (!EmulatorController.isEmulatorRunning()) {
            System.out.println("1. Emülatör çalışmıyor. Başlatılıyor...");
            EmulatorController.startEmulator();

            System.out.println("2. Emülatörün açılması için 90 saniye bekleniyor...");
            Thread.sleep(90000); // 90 saniye bekle

            // 3. Emülatörün online olmasını bekle
            System.out.println("3. Emülatörün online olması bekleniyor...");
            boolean isOnline = EmulatorController.waitForEmulatorOnline(120); // 120 saniye

            if (!isOnline) {
                // Son çare: ADB'yi tamamen resetle
                System.out.println("4. Emülatör hala online değil. ADB tam reset...");
                Runtime.getRuntime().exec("adb kill-server");
                Thread.sleep(5000);
                Runtime.getRuntime().exec("adb start-server");
                Thread.sleep(10000);

                if (!EmulatorController.isEmulatorOnline()) {
                    throw new RuntimeException("Emülatör online duruma getirilemedi!");
                }
            }
        } else {
            System.out.println("1. Emülatör zaten çalışıyor. Online kontrolü yapılıyor...");

            // Çalışıyor ama offline olabilir
            if (!EmulatorController.isEmulatorOnline()) {
                System.out.println("Emülatör çalışıyor ama offline. ADB resetleniyor...");
                EmulatorController.resetAdbConnection();
                Thread.sleep(15000);
            }
        }

        // 4. Appium sunucusunu başlat
        System.out.println("5. Appium sunucusu başlatılıyor...");
        AppiumServerController.startServer();

        // 5. Ek bekleme
        System.out.println("6. Appium bağlantısı için 15 saniye bekleniyor...");
        Thread.sleep(15000);

        // 6. Appium Driver'ı başlat
        System.out.println("7. Appium driver başlatılıyor...");
        getAppiumDriver();

        System.out.println("=== '" + appName + "' UYGULAMASI BAŞARIYLA AÇILDI ===");
    }
}