package utils;

import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;

public class AppiumServerController {

    private static AppiumDriverLocalService service;

    /**
     * Appium sunucusunu varsayılan IP ve port üzerinden başlatır.
     */
    public static void startServer() {
        System.out.println("Appium sunucusu başlatılıyor...");

        // Appium sunucusunu 127.0.0.1 adresi ve 4723 portu ile yapılandır
        service = new AppiumServiceBuilder()
                .withIPAddress("127.0.0.1")
                .usingPort(4723)
                .build();
        
        // Sunucuyu başlat
        service.start();

        System.out.println("Appium sunucusu başarıyla başlatıldı: " + service.getUrl());
    }

    /**
     * Başlatılmış olan Appium sunucusunu durdurur.
     */
    public static void stopServer() {
        if (service != null && service.isRunning()) {
            System.out.println("Appium sunucusu kapatılıyor...");
            service.stop();
            System.out.println("Appium sunucusu başarıyla kapatıldı.");
        } else {
            System.out.println("Appium sunucusu zaten çalışmıyor veya başlatılmamış.");
        }
    }
}
