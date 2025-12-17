package stepDefinitions;

import io.cucumber.java.AfterAll;
import io.cucumber.java.BeforeAll;
import utils.AppiumServerController;
import utils.EmulatorController;

public class Hooks {

    @BeforeAll
    public static void beforeAll() {
        // Bu metot, kontrolün manuel adımlara devredilmesi için geçici olarak devre dışı bırakılmıştır.
        // Ortam kurulumu artık feature dosyalarındaki adımlarla yönetilecektir.
        /*
        if (!EmulatorController.isEmulatorRunning()) {
            System.out.println("Emülatör çalışmıyor. Başlatılıyor...");
            EmulatorController.startEmulator();
            
            System.out.println("Emülatörün açılması için 30 saniye bekleniyor...");
            try {
                Thread.sleep(30000); 
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            System.out.println("Emülatör bekleme tamamlandı.");
        } else {
            System.out.println("Emülatör zaten çalışıyor.");
        }

        AppiumServerController.startServer();

        System.out.println("Kurulum tamamlandı. Testler başlıyor.");
        */
    }

    @AfterAll
    public static void afterAll() {
        // Bu metot, kontrolün manuel adımlara devredilmesi için geçici olarak devre dışı bırakılmıştır.
        // Ortam temizliği artık feature dosyalarındaki adımlarla yönetilecektir.
        /*
        System.out.println("Tüm testlerden sonra temizlik işlemleri başlıyor...");

        AppiumServerController.stopServer();

        EmulatorController.stopEmulator();

        System.out.println("Temizlik işlemleri tamamlandı.");
        */
    }
}
