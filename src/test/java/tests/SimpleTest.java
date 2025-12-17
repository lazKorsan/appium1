package tests;

import io.appium.java_client.AppiumDriver;
import utilities.Driver;

public class SimpleTest {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Basit test başlıyor...");

        try {
            AppiumDriver driver = Driver.getAppiumDriver();
            System.out.println("Driver başarıyla alındı!");

            // 10 saniye bekleyip ekran görüntüsü al
            Thread.sleep(10000);

            // Driver'ı kapat
            Driver.quitAppiumDriver();
            System.out.println("Test başarıyla tamamlandı!");

        } catch (Exception e) {
            System.err.println("Test sırasında hata: " + e.getMessage());
            e.printStackTrace();
        }
    }
}