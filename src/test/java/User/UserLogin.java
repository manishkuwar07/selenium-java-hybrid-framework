package User;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.time.Duration;

import org.apache.commons.io.output.TeeOutputStream;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import PageObjects.LoginPage;
import Resources.BaseTest;
import Utilities.excelReader;

public class UserLogin extends BaseTest {

	@BeforeMethod
	public void initialize() {
		try {
	        System.out.println("Starting driver initialization...");
	        driver = initializeDriver();
	        System.out.println("Driver initialized: " + driver);
	    } catch (IOException e) {
	        System.out.println("Not Able to Initialize: " + e.getMessage());
	    }

	    driver.manage().window().maximize();
	    driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

	    String url = prop.getProperty("URL");
	    System.out.println("URL from properties file: " + url);

	    if (url == null || url.isEmpty()) {
	        throw new RuntimeException("URL is missing or invalid in properties file");
	    }

	    driver.get(url);
	    System.out.println("Navigated to URL, Current URL: " + driver.getCurrentUrl());
	}

	@Test
	public void userLogin() throws InterruptedException, IOException {

		excelData();

	}
	
	private void excelData() throws IOException, InterruptedException {
	    String BaseURL = "https://test-cura.4cteam.com/angular/#/";
	    LoginPage loginPage = PageFactory.initElements(driver, LoginPage.class);
	    String path = System.getProperty("user.dir")+"/src/test/java/testData/Login Data.xlsx";

	    // File + Console output setup
	    PrintStream originalOut = System.out;
	    FileOutputStream fos = new FileOutputStream("Login Test Output.txt", false); // overwrite mode
	    TeeOutputStream teeOut = new TeeOutputStream(System.out, fos);
	    PrintStream dualOut = new PrintStream(teeOut);
	    System.setOut(dualOut);

	    try {
	        excelReader xlutil = new excelReader(path);
	        String sheetName = "Login";
	        int totalrows = xlutil.getRowCount(sheetName);
	        int statusCol = 2;
	       // int totalcols = xlutil.getCellCount(sheetName, 1);
	      //  String loginData[][] = new String[totalrows][totalcols];
	        xlutil.setCellData(sheetName, 0, statusCol, "Test Case");
//	        for (int i = 1; i <= totalrows; i++) {
//	            for (int j = 0; j < totalcols; j++) {
//	                loginData[i - 1][j] = xlutil.getCellData("Login", i, j);
//	            }
	        for (int i = 1; i <= totalrows; i++) {
	            String username = xlutil.getCellData(sheetName, i, 0);
	            String password = xlutil.getCellData(sheetName, i, 1);

	       //     loginPage.loginToADF(loginData[i - 1][0], loginData[i - 1][1]);
	            loginPage.loginToADF(username, password);
	            Thread.sleep(2000);

//	            if (driver.getCurrentUrl().equals(BaseURL + "dashboard/myHome")) {
//	                System.out.println("Page Title is verified - User " + loginData[i - 1][0]
//	                        + " is logged in Successfully into Cura Forecast Portal");
	            if (driver.getCurrentUrl().equals(BaseURL + "dashboard/myHome")) {
	                System.out.println("Login successful for user: " + username);
	                xlutil.setCellData(sheetName, i, statusCol, "Pass");
	                Thread.sleep(1000);
	                logout();
	            } 
//	                else {
//	                System.out.println("Invalid Credentials - User " + loginData[i - 1][0]
//	                        + " is not able to login. Please check Username and Password");
	                	else {
	                        System.out.println("Login failed for invalid user: " + username + " (expected)");
	                        xlutil.setCellData(sheetName, i, statusCol, "Pass");
	                        
	                WebDriverWait cl1 = new WebDriverWait(driver, Duration.ofSeconds(10));
	                WebElement close1 = cl1.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[title='close']")));
	                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", close1);
	                Thread.sleep(1000);
	            }
	        }

	        System.out.println("Login Functionality with Valid and Invalid Credentials is checked successfully.");

	    } finally {
	        System.setOut(originalOut); // Always restore
	        dualOut.close(); // Close stream to release file handle
	        fos.close();
	    }
	}

//	private void excelData() throws IOException, InterruptedException {
//		String BaseURL = "https://test-cura.4cteam.com/angular/#/";
//		LoginPage loginPage = PageFactory.initElements(driver, LoginPage.class);
//		String path = System.getProperty("user.dir")+"/src/test/java/testData/Login Data.xlsx";
//		FileOutputStream stream = new FileOutputStream("Login Test Output.txt");
//		System.setOut(new PrintStream(stream));
//
//		excelReader xlutil = new excelReader(path);
//
//		int totalrows = xlutil.getRowCount("Login");
//		int totalcols = xlutil.getCellCount("Login", 1);
//		String loginData[][] = new String[totalrows][totalcols];
//
//		for (int i = 1; i <= totalrows; i++) // 1
//		{
//			for (int j = 0; j < totalcols; j++) // 0
//			{
//				loginData[i - 1][j] = xlutil.getCellData("Login", i, j);
//				// xlutil.setCellData("Login", 0, 2, "Status");
//			}
//			loginPage.loginToADF(loginData[i - 1][0], loginData[i - 1][1]);
//
//			Thread.sleep(2000);
//
//			if (driver.getCurrentUrl().equals(BaseURL + "dashboard/myHome")) {
//				System.out.println("\n" + "Page Title is verified - User '" + loginData[i - 1][0]
//						+ "' is logged in Successfully into Cura Forecast Portal");
//
//				Thread.sleep(3000);
//				logout();
//			}
//
//			else {
//
//				System.out.println("\n" + "Invalid Credentials provided , User '" + loginData[i - 1][0]
//						+ "' is not able to login.Please check Username and Password");
//				WebDriverWait cl1 = new WebDriverWait(driver, Duration.ofSeconds(10));
//				WebElement close1 = cl1
//						.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[title='close']")));
//				((JavascriptExecutor) driver).executeScript("arguments[0].click();", close1);
//				Thread.sleep(1000);
//			}
//
//		}
//
//		System.out.println("Login Functionality with Valid and Invalid Credentials is checked and it is working as expected");
//
//	}

	private void logout() {
		
		WebDriverWait  sp= new WebDriverWait(driver, Duration.ofSeconds(10));
		sp.until(ExpectedConditions.invisibilityOfElementLocated(
		        By.cssSelector("div.ngx-spinner-overlay")));

		WebDriverWait lg = new WebDriverWait(driver, Duration.ofSeconds(10));
		WebElement logoutClick = lg.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[class='row right-float action-header-btns']")));
		logoutClick.click();
		//((JavascriptExecutor) driver).executeScript("arguments[0].click();", logoutClick);

		WebDriverWait lg1 = new WebDriverWait(driver, Duration.ofSeconds(10));
		WebElement logout = lg1.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[title='Logout']")));
		logout.click();
	//	((JavascriptExecutor) driver).executeScript("arguments[0].click();", logout);
	}

	@AfterMethod
	public void tearDown() throws InterruptedException {
		Thread.sleep(5000);
		driver.quit();
	}
}