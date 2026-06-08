package User;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.time.Duration;
import java.util.List;

import org.apache.commons.io.output.TeeOutputStream;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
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

public class UserPrograms extends BaseTest {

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
        if (url == null || url.isEmpty()) {
            throw new RuntimeException("URL is missing or invalid in properties file");
        }

        driver.get(url);
        System.out.println("Navigated to URL: " + driver.getCurrentUrl());
    }

    @Test
    public void userprograms() throws IOException, InterruptedException {
        excelData();
    }

    private void excelData() throws IOException, InterruptedException {
        String BaseURL = "https://test-cura.4cteam.com/angular/#/";
        LoginPage loginPage = PageFactory.initElements(driver, LoginPage.class);
        String path = System.getProperty("user.dir") + "/src/test/java/testData/program Permissions.xlsx";

        PrintStream originalOut = System.out;
        FileOutputStream fos = new FileOutputStream("Program Test Output.txt", false);
        TeeOutputStream teeOut = new TeeOutputStream(System.out, fos);
        PrintStream dualOut = new PrintStream(teeOut);
        System.setOut(dualOut);

        try {
            excelReader xlutil = new excelReader(path);
            String sheetName = "ProgramPermissions";
            int totalRows = xlutil.getRowCount(sheetName);
            int statusCol = 2;
            xlutil.setCellData(sheetName, 0, statusCol, "Test Case");

            if (totalRows == 0) {
                System.out.println("No valid users found in Excel sheet: " + sheetName);
                return;
            }

            for (int i = 1; i <= totalRows; i++) {
                String username = xlutil.getCellData(sheetName, i, 0);
                String password = xlutil.getCellData(sheetName, i, 1);

                // Skip completely blank rows
                if ((username == null || username.trim().isEmpty()) &&
                    (password == null || password.trim().isEmpty())) {
                    System.out.println("Row " + i + " is empty. Skipping...");
                    continue;
                }

                // login
                loginPage.loginToADF(username, password);

                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
                wait.until(ExpectedConditions.urlContains("dashboard/myHome"));

                if (driver.getCurrentUrl().equals(BaseURL + "dashboard/myHome")) {
                    System.out.println("Login successful for user: " + username);
                    xlutil.setCellData(sheetName, i, statusCol, "Pass");

                    // --- program labels pagination ---
                    By labelLocator = By.cssSelector("[name='center'] [col-id='program_Name']");
                    By nextBtnLocator = By.xpath("(//*[@class='ag-icon ag-icon-next'])[1]");

                    String previousFirstLabel = "";

                    while (true) {
                        List<WebElement> labels = driver.findElements(labelLocator);
                        if (labels.isEmpty()) {
                            System.out.println("No labels found on this page. Ending pagination.");
                            break;
                        }

                        String currentFirstLabel = labels.get(0).getText().trim();
                        if (currentFirstLabel.equals(previousFirstLabel)) {
                            System.out.println("Same first label detected. Ending pagination.");
                            break;
                        }
                        previousFirstLabel = currentFirstLabel;

                        // Click all program labels on current page
                        for (int j = 0; j < labels.size(); j++) {
                            boolean clicked = false;
                            int retry = 0;
                            while (!clicked && retry < 3) {
                                try {
                                    WebElement label = driver.findElements(labelLocator).get(j);
                                    String labelText = label.getText().trim();
                                    System.out.println("Clicking on program Label: " + labelText);
                                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", label);
                                    clicked = true;

                                    Thread.sleep(300); // small pause to stabilize DOM
                                } catch (StaleElementReferenceException e) {
                                    System.out.println("Label stale, retrying...");
                                    retry++;
                                } catch (Exception e) {
                                    System.out.println("Unexpected error clicking label: " + e.getMessage());
                                    break;
                                }
                            }
                        }

                        // --- Handle pagination ---
                        try {
                            WebElement nextBtn = wait.until(ExpectedConditions.presenceOfElementLocated(nextBtnLocator));
                            boolean disabled = Boolean.parseBoolean(nextBtn.getDomProperty("disabled"));

                            if (!disabled && nextBtn.isEnabled()) {
                                System.out.println("Clicking Next button...");
                                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", nextBtn);

                                // Wait until first label changes
                                boolean newPageLoaded = false;
                                for (int retry = 0; retry < 10; retry++) {
                                    Thread.sleep(500);
                                    List<WebElement> newLabels = driver.findElements(labelLocator);
                                    if (!newLabels.isEmpty()) {
                                        String newFirst = newLabels.get(0).getText().trim();
                                        if (!newFirst.equals(previousFirstLabel)) {
                                            newPageLoaded = true;
                                            break;
                                        }
                                    }
                                }

                                if (!newPageLoaded) {
                                    System.out.println("Pagination did not move forward. Ending pagination.");
                                    break;
                                }
                            } else {
                                System.out.println("Next button disabled. Ending pagination.");
                                break;
                            }
                        } catch (Exception e) {
                            System.out.println("Next button not found or page did not load properly. Ending pagination.");
                            break;
                        }
                    }

                    logout();
                } else {
                    System.out.println("Login failed for user: " + username);
                    xlutil.setCellData(sheetName, i, statusCol, "Fail");

                    // Close modal/alert if present
                    try {
                        WebDriverWait cl1 = new WebDriverWait(driver, Duration.ofSeconds(5));
                        WebElement close1 = cl1.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[title='close']")));
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", close1);
                    } catch (Exception e) {
                        // No modal appeared
                    }
                }
            }

            System.out.println("Programs assigned to the user functionality checked successfully.");

        } finally {
            System.setOut(originalOut);
            dualOut.close();
            fos.close();
        }
    }

    private void logout() {
        WebDriverWait sp = new WebDriverWait(driver, Duration.ofSeconds(10));
        sp.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div.ngx-spinner-overlay")));

        WebDriverWait lg = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement logoutClick = lg.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[class='row right-float action-header-btns']")));
        logoutClick.click();

        WebDriverWait lg1 = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement logout = lg1.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[title='Logout']")));
        logout.click();
    }

    @AfterMethod
    public void tearDown() {
        driver.quit();
    }
}
