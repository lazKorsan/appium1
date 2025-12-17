package utilities;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.NoSuchSessionException;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

public class Driver {
    private Driver() {
    }

    private static UiAutomator2Options options;
    private static AppiumDriver driver;

    public static AppiumDriver getAppiumDriver() {
        if (driver == null) {
            System.out.println("=== APPIUM DRIVER BAŞLATILIYOR ===");

            switch (ConfigReader.getProperty("platformName")) {
                case "Android":
                    options = new UiAutomator2Options();
                    options.setPlatformName("Android").setAutomationName("UiAutomator2");
                    options.setAppPackage("com.wise.querycart");
                    options.setAppActivity("com.wise.querycart.MainActivity");
                    options.setNoReset(true);
                    options.autoGrantPermissions();

                    // Offline sorunu için özel ayarlar
                    options.setCapability("skipDeviceInitialization", false);
                    options.setCapability("skipServerInstallation", false);
                    options.setCapability("ignoreUnimportantViews", true);
                    options.setCapability("disableAndroidWatchers", true);
                    options.setCapability("adbExecTimeout", 120000); // 120 saniye
                    options.setCapability("androidDeviceReadyTimeout", 180); // 180 saniye
                    options.setCapability("newCommandTimeout", 1200); // 1200 saniye
                    options.setCapability("appWaitDuration", 120000);
                    options.setNewCommandTimeout(Duration.ofMinutes(20));

                    System.out.println("Driver options hazır. Bağlantı deneniyor...");

                    int maxRetries = 3;
                    for (int retry = 1; retry <= maxRetries; retry++) {
                        try {
                            System.out.println("Bağlantı denemesi #" + retry + " (http://127.0.0.1:4723)");

                            driver = new AndroidDriver(
                                    new URL("http://127.0.0.1:4723"), options
                            );

                            System.out.println("✅ Driver başarıyla başlatıldı!");
                            System.out.println("Session ID: " + driver.getSessionId());
                            break;

                        } catch (Exception e) {
                            System.err.println("❌ Driver başlatma hatası (deneme " + retry + "): " + e.getMessage());

                            if (retry < maxRetries) {
                                try {
                                    System.out.println("30 saniye bekleyip tekrar deniyoruz...");
                                    Thread.sleep(30000);

                                    // ADB'yi resetle
                                    try {
                                        Runtime.getRuntime().exec("adb reconnect");
                                        Thread.sleep(5000);
                                    } catch (Exception ex) {
                                        System.out.println("ADB reset hatası: " + ex.getMessage());
                                    }
                                } catch (InterruptedException ie) {
                                    Thread.currentThread().interrupt();
                                }
                            } else {
                                throw new RuntimeException("Driver " + maxRetries + " kez denenmesine rağmen başlatılamadı: " + e.getMessage());
                            }
                        }
                    }
                    break;
                case "IOS":
                    // IOS kodu
                    break;
                default:
                    throw new RuntimeException("Desteklenmeyen Platform");
            }
        } else {
            System.out.println("Driver zaten başlatılmış. Mevcut driver döndürülüyor.");
        }
        return driver;
    }

    public static void startActivity(String appPackage, String appActivity, boolean noReset) {
        if (getAppiumDriver() instanceof AndroidDriver) {
            UiAutomator2Options options = new UiAutomator2Options();
            options.setPlatformName("Android").setAutomationName("UiAutomator2");
            options.setAppPackage(appPackage);
            options.setAppActivity(appActivity);
            options.setNoReset(noReset); // noReset ayarı

            try {
                // Mevcut sürücüyle yeni bir aktivite başlatılıyor
                ((AndroidDriver) getAppiumDriver()).startActivity(
                        new io.appium.java_client.android.Activity(appPackage, appActivity)
                );
            } catch (Exception e) {
                throw new RuntimeException("Aktivite başlatılamadı: " + e.getMessage());
            }
        } else {
            throw new UnsupportedOperationException("Bu özellik yalnızca Android cihazlar için geçerlidir.");
        }
    }

    public static void terminateChrome() {
        if (driver != null) {
            try {
                ((AndroidDriver) driver).terminateApp("com.android.chrome");
            } catch (Exception e) {
                System.out.println("Chrome kapatılamadı: " + e.getMessage());
            }
        }
    }

    public static void quitAppiumDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}