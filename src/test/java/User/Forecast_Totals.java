package User;

import Resources.BaseTest;
import PageObjects.LoginPage;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.*;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class Forecast_Totals extends BaseTest {

    private WebDriverWait wait;

    // ================= COLUMN CLASSIFICATION =================

    private static final Set<String> ADDITIVE_COLUMNS = Set.of(
        "project_BUDGET",
        "revised_BUDGET",
        "project_ACTUALS_TO_DT",
        "project_ETC",
        "project_EAC",
        "contracts",
        "remaining_CONTRACTS",
        "purchase_ORDERS",
        "remaining_PURCHASE_ORDER",
        "material_REQ",
        "remaining_MATERIAL_REQUISITION",
        "commitments",
        "unassignedCommitments",
        "cy_BUDGET",
        "cy_REVISED_BUDGET",
        "cy_ACTUALS_TO_DT",
        "cy_ETC",
        "cy_EAC"
    );

    private static final Set<String> ZERO_TOLERANT_COLUMNS = Set.of(
        "project_ETC_HRS",
        "project_eac_hrs",
        "actuals_TO_DT_HRS",
        "cy_ETC_HRS",
        "cy_EAC_HRS",
        "cy_actual_to_DT_HRS",
        "prior_MON_ACTUALS_HRS",
        "prior_MON_VARNCE_HRS",
        "project_PRIOR_MON_EAC_HRS",
        "cy_PRIOR_MON_EAC_HRS",
        "cy_pri_Mon_EAC_Variance_HRS",
        "actual_HRS"
    );

    private static final Set<String> DERIVED_COLUMNS = Set.of(
        "project_BUDGET_VARIANCE",
        "cy_BUDGET_VARIANCE"
    );

    private static final List<String> ALL_COLUMNS = List.of(
        "project_BUDGET",
        "revised_BUDGET",
        "project_ACTUALS_TO_DT",
        "project_ETC",
        "project_ETC_HRS",
        "project_EAC",
        "project_eac_hrs",
        "project_BUDGET_VARIANCE",
        "actuals_TO_DT_HRS",
        "contracts",
        "remaining_CONTRACTS",
        "purchase_ORDERS",
        "remaining_PURCHASE_ORDER",
        "material_REQ",
        "remaining_MATERIAL_REQUISITION",
        "commitments",
        "unassignedCommitments",
        "cy_BUDGET",
        "cy_REVISED_BUDGET",
        "cy_ACTUALS_TO_DT",
        "cy_ETC",
        "cy_EAC",
        "prior_MON_FCAST",
        "prior_MON_ACTUALS",
        "prior_MON_VARNCE",
        "project_PRIOR_MON_EAC",
        "cy_PRIOR_MON_EAC",
        "prior_MON_EAC_VAR",
        "cy_PRIOR_MON_EAC_VAR",
        "prior_YEAR_ACTUALS",
        "Accrual",
        "vendor_Actuals",
        "c_Month",
        "y0_Dec",
        "y1_Jan",
        "y1_Feb",
        "y1_Mar",
        "y1_Apr",
        "y1_May",
        "y1_June",
        "y1_July",
        "y1_Aug"
    );

    // ================= SETUP =================

    @BeforeMethod
    public void setup() throws IOException {
        driver = initializeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        driver.get(prop.getProperty("URL"));
    }

    // ================= TEST =================

    @Test
    public void verify_ProjectForecast_Totals_AllColumns() throws Exception {

        // ---------- LOGIN ----------
        LoginPage loginPage = PageFactory.initElements(driver, LoginPage.class);
        loginPage.loginToADF("manish.kuwar", "Manish@123");
        wait.until(ExpectedConditions.urlContains("dashboard"));
        System.out.println("✅ Logged in successfully");

        // ---------- PROJECT LIST ----------
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".ag-root-wrapper")));
        Thread.sleep(1500);

        WebElement projectFilter =
            wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'ag-floating-filter')]//input")));

        projectFilter.clear();
        projectFilter.sendKeys("CV3.2 validation project", Keys.ENTER);
        Thread.sleep(1500);

        wait.until(ExpectedConditions.elementToBeClickable(
            By.cssSelector(".ag-center-cols-container .ag-row"))).click();

        System.out.println("✅ Project selected");

        // ---------- FORECAST GRID ----------
        wait.until(ExpectedConditions.elementToBeClickable(
            By.cssSelector("[title='Project Forecast']"))).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.cssSelector(".ag-root-wrapper")));

        System.out.println("✅ Project Forecast grid loaded");

        // 🔍 ZOOM TO 25% (ONLY CHANGE)
        zoomOutTo25Percent();
        System.out.println("🔍 Zoom set to 25% on Forecast screen");

        // ---------- RESOURCE CATEGORY FILTER ----------
        WebElement resCatFilter =
            wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//input[contains(@aria-label,'Resource Category') and contains(@aria-label,'Filter')]")));

        resCatFilter.clear();
        resCatFilter.sendKeys("Other", Keys.ENTER);
        Thread.sleep(1500);

        System.out.println("✅ Resource Category filtered as 'Other'");
        System.out.println("\n================ VALIDATION STARTED ================\n");

        for (String colId : ALL_COLUMNS) {
            validateColumn(colId);
        }

        System.out.println("\n================ ALL VALIDATIONS COMPLETED ================\n");
    }

    // ================= VALIDATION =================

    private void validateColumn(String colId) throws Exception {

        System.out.println("Column : " + colId);

        if (DERIVED_COLUMNS.contains(colId)) {
            System.out.println("⚠ Skipped (Derived / Non-additive column)");
            System.out.println("--------------------------------------------");
            return;
        }

        scrollColumnIntoView(colId);

        BigDecimal calculatedSum = calculateDetailSum(colId);
        BigDecimal displayedAgg = findMatchingAggregate(colId, calculatedSum);

        System.out.println("Calculated SUM : " + calculatedSum);
        System.out.println("Displayed AGG  : " + displayedAgg);
        System.out.println("--------------------------------------------");

        if (ZERO_TOLERANT_COLUMNS.contains(colId) && displayedAgg == null) {
            Assert.assertEquals(calculatedSum, BigDecimal.ZERO);
            return;
        }

        Assert.assertEquals(
            calculatedSum,
            displayedAgg,
            "❌ Mismatch for column: " + colId
        );
    }

    // ================= HELPERS =================

    private BigDecimal calculateDetailSum(String colId) {

        List<WebElement> rows =
            driver.findElements(By.cssSelector(".ag-center-cols-container .ag-row"));

        BigDecimal sum = BigDecimal.ZERO;

        for (WebElement row : rows) {

            List<WebElement> cells =
                row.findElements(By.cssSelector("[col-id='" + colId + "']"));

            if (cells.isEmpty()) {
                continue;
            }

            sum = sum.add(parseAmount(cells.get(0).getText()));
        }
        return sum;
    }

    private BigDecimal findMatchingAggregate(String colId, BigDecimal expected) {

        scrollColumnIntoView(colId);

        List<WebElement> candidates =
            driver.findElements(By.cssSelector("[row-id^='b-'] [col-id='" + colId + "']"));

        for (WebElement cell : candidates) {
            BigDecimal val = parseAmount(cell.getText());
            if (val.compareTo(expected) == 0) {
                return val;
            }
        }

        if (ZERO_TOLERANT_COLUMNS.contains(colId)) {
            return null;
        }

        throw new RuntimeException(
            "No displayed aggregate matches calculated sum for column: " + colId);
    }

    private void scrollColumnIntoView(String colId) {

        JavascriptExecutor js = (JavascriptExecutor) driver;

        for (int i = 0; i < 15; i++) {
            if (!driver.findElements(By.cssSelector("[col-id='" + colId + "']")).isEmpty()) {
                return;
            }
            js.executeScript(
                "document.querySelector('.ag-center-cols-viewport').scrollLeft += 400");
        }
    }

    private void zoomOutTo25Percent() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.body.style.zoom='25%'");
    }

    private BigDecimal parseAmount(String text) {

        if (text == null) return BigDecimal.ZERO;

        text = text.trim();
        if (text.isEmpty() || text.equals("-")) return BigDecimal.ZERO;

        if (text.startsWith("(") && text.endsWith(")")) {
            text = "-" + text.substring(1, text.length() - 1);
        }

        text = text.replace(",", "").replace("$", "");
        return new BigDecimal(text);
    }
}
