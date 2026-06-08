package Resources;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import io.github.bonigarcia.wdm.WebDriverManager;

public class BaseTest {

	public static WebDriver driver;
	public static Properties prop;

	public static WebDriver initializeDriver() throws IOException {

		// Load properties file
		prop = new Properties();
		FileInputStream fis = new FileInputStream(
				System.getProperty("user.dir") + "\\src\\main\\java\\base\\config.properties");
		prop.load(fis);

		String browserName = prop.getProperty("browser");

		if (browserName.contains("chrome")) {
			ChromeOptions options = new ChromeOptions();

			// Setup ChromeDriver
			WebDriverManager.chromedriver().setup();

			// Headless support
			if (browserName.contains("headless")) {
				options.addArguments("--headless=new");
				options.addArguments("--disable-gpu");
			}

			// Incognito & disable cache
			options.addArguments("--incognito");
			options.addArguments("--disable-application-cache");
			options.addArguments("--disk-cache-size=0");

			driver = new ChromeDriver(options);
		}

		driver.manage().window().maximize();
		driver.manage().deleteAllCookies();

		// Safe browser cleanup

		return driver;
	}

	/**
	 * Safely clears cookies, localStorage, and sessionStorage. Avoids errors with
	 * "data:" URLs and CDP issues.
	 */

}
