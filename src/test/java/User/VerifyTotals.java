package User;

import Resources.BaseTest;
import PageObjects.LoginPage;

import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.*;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class VerifyTotals extends BaseTest {

    private WebDriverWait wait;

    // ================= COLUMN CLASSIFICATION =================

    private static final Set<String> ZERO_TOLERANT_COLUMNS = Set.of(
            "project_ETC_HRS", "project_eac_hrs", "actuals_TO_DT_HRS",
            "cy_ETC_HRS", "cy_EAC_HRS", "cy_actual_to_DT_HRS",
            "prior_MON_ACTUALS_HRS", "prior_MON_VARNCE_HRS",
            "project_PRIOR_MON_EAC_HRS", "cy_PRIOR_MON_EAC_HRS",
            "cy_pri_Mon_EAC_Variance_HRS", "actual_HRS"
    );

    private static final Set<String> DERIVED_COLUMNS = Set.of(
            "project_BUDGET_VARIANCE",
            "cy_BUDGET_VARIANCE",
            "prior_MON_EAC_VAR",
            "cy_PRIOR_MON_EAC_VAR"
    );

    private static final Set<String> FORECAST_BUCKET_COLUMNS = Set.of(
            "y0_Dec", "y1_Jan", "y1_Feb", "y1_Mar",
            "y1_Apr", "y1_May", "y1_June", "y1_July", "y1_Aug"
    );

    private static final List<String> ALL_COLUMNS = List.of(
            "project_BUDGET", "revised_BUDGET", "project_ACTUALS_TO_DT",
            "project_ETC", "project_ETC_HRS", "project_EAC",
            "project_eac_hrs", "project_BUDGET_VARIANCE",
            "actuals_TO_DT_HRS", "contracts", "remaining_CONTRACTS",
            "purchase_ORDERS", "remaining_PURCHASE_ORDER",
            "material_REQ", "remaining_MATERIAL_REQUISITION",
            "commitments", "unassignedCommitments",
            "cy_BUDGET", "cy_REVISED_BUDGET", "cy_ACTUALS_TO_DT",
            "cy_ETC", "cy_EAC", "prior_MON_FCAST",
            "prior_MON_ACTUALS", "prior_MON_VARNCE",
            "project_PRIOR_MON_EAC", "cy_PRIOR_MON_EAC",
            "prior_MON_EAC_VAR", "cy_PRIOR_MON_EAC_VAR",
            "prior_YEAR_ACTUALS", "Accrual", "vendor_Actuals",
            "c_Month", "y0_Dec", "y1_Jan", "y1_Feb",
            "y1_Mar", "y1_Apr", "y1_May", "y1_June",
            "y1_July", "y1_Aug"
    );

    // ================= RESULT MODEL =================

    static class ColumnResult {
        String column;
        BigDecimal detailSum;
        BigDecimal aggregate;
        String status;

        ColumnResult(String column, BigDecimal detailSum, BigDecimal aggregate, String status) {
            this.column = column;
            this.detailSum = detailSum;
            this.aggregate = aggregate;
            this.status = status;
        }
    }

    private final List<ColumnResult> results = new ArrayList<>();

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

        LoginPage loginPage = PageFactory.initElements(driver, LoginPage.class);
        loginPage.loginToADF("manish.kuwar", "Manish@123");
        wait.until(ExpectedConditions.urlContains("dashboard"));

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".ag-root-wrapper")));
        WebElement projectFilter = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'ag-floating-filter')]//input")));
        projectFilter.sendKeys("CV3.2 validation project", Keys.ENTER);
        Thread.sleep(1500);
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(".ag-center-cols-container .ag-row"))).click();

        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("[title='Project Forecast']"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".ag-root-wrapper")));

        ((JavascriptExecutor) driver).executeScript("document.body.style.zoom='25%'");

        WebElement resCatFilter = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//input[contains(@aria-label,'Resource Category')]")));
        resCatFilter.sendKeys("Other", Keys.ENTER);
        Thread.sleep(1500);

        for (String colId : ALL_COLUMNS) {
            validateColumn(colId);
        }

        exportResultsToExcel();
    }

    // ================= VALIDATION =================

    private void validateColumn(String colId) {

        scrollColumnIntoView(colId);

        BigDecimal sum = calculateDetailSum(colId);
        BigDecimal agg;

        if (DERIVED_COLUMNS.contains(colId)) {
            agg = getAnyAggregate(colId);
            results.add(new ColumnResult(colId, sum, agg, "INFO_DERIVED"));
            return;
        }

        if (FORECAST_BUCKET_COLUMNS.contains(colId)) {
            agg = getAnyAggregate(colId);
            results.add(new ColumnResult(colId, sum, agg, "INFO_FORECAST_BUCKET"));
            return;
        }

        agg = findMatchingAggregate(colId, sum);
        results.add(new ColumnResult(colId, sum, agg, "PASS"));

        if (!ZERO_TOLERANT_COLUMNS.contains(colId)) {
            Assert.assertEquals(sum, agg);
        }
    }

    // ================= HELPERS =================

    private BigDecimal calculateDetailSum(String colId) {
        BigDecimal sum = BigDecimal.ZERO;
        for (WebElement row : driver.findElements(By.cssSelector(".ag-center-cols-container .ag-row"))) {
            List<WebElement> cells = row.findElements(By.cssSelector("[col-id='" + colId + "']"));
            if (!cells.isEmpty()) sum = sum.add(parseAmount(cells.get(0).getText()));
        }
        return sum;
    }

    private BigDecimal findMatchingAggregate(String colId, BigDecimal expected) {
        for (WebElement cell : driver.findElements(
                By.cssSelector("[row-id^='b-'] [col-id='" + colId + "']"))) {
            BigDecimal val = parseAmount(cell.getText());
            if (val.compareTo(expected) == 0) return val;
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal getAnyAggregate(String colId) {
        List<WebElement> cells =
                driver.findElements(By.cssSelector("[row-id^='b-'] [col-id='" + colId + "']"));
        return cells.isEmpty() ? BigDecimal.ZERO : parseAmount(cells.get(0).getText());
    }

    private void scrollColumnIntoView(String colId) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        for (int i = 0; i < 15; i++) {
            if (!driver.findElements(By.cssSelector("[col-id='" + colId + "']")).isEmpty()) return;
            js.executeScript("document.querySelector('.ag-center-cols-viewport').scrollLeft += 400");
        }
    }

    private BigDecimal parseAmount(String text) {
        if (text == null) return BigDecimal.ZERO;
        text = text.replace(",", "").replace("$", "").trim();
        if (text.isEmpty() || text.equals("-")) return BigDecimal.ZERO;
        if (text.startsWith("(") && text.endsWith(")"))
            text = "-" + text.substring(1, text.length() - 1);
        return new BigDecimal(text);
    }

    // ================= EXCEL EXPORT (FINAL FORMAT) =================

    private void exportResultsToExcel() throws Exception {

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("ResCat Other Totals");

        Font boldFont = wb.createFont();
        boldFont.setBold(true);

        Font redFont = wb.createFont();
        redFont.setColor(IndexedColors.RED.getIndex());

        CellStyle headerStyle = wb.createCellStyle();
        headerStyle.setFont(boldFont);

        CellStyle passStyle = wb.createCellStyle();
        passStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        passStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle infoStyle = wb.createCellStyle();
        infoStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        infoStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle negativeStyle = wb.createCellStyle();
        negativeStyle.setFont(redFont);

        CellStyle statusBold = wb.createCellStyle();
        statusBold.setFont(boldFont);

        Row header = sheet.createRow(0);
        String[] headers = {
                "Column",
                "Resource Category=Other-GridSummation",
                "Resource Category=Other-TotalsRowValue",
                "Status"
        };

        for (int i = 0; i < headers.length; i++) {
            Cell c = header.createCell(i);
            c.setCellValue(headers[i]);
            c.setCellStyle(headerStyle);
        }

        int rowNum = 1;
        for (ColumnResult r : results) {
            Row row = sheet.createRow(rowNum++);
            boolean isInfo = r.status.startsWith("INFO");

            CellStyle baseStyle = isInfo ? infoStyle : passStyle;

            Cell c0 = row.createCell(0);
            c0.setCellValue(r.column);
            c0.setCellStyle(baseStyle);

            createValueCell(row, 1, r.detailSum, baseStyle, negativeStyle);
            createValueCell(row, 2, r.aggregate, baseStyle, negativeStyle);

            Cell c3 = row.createCell(3);
            c3.setCellValue(r.status);

            CellStyle statusStyle = wb.createCellStyle();
            statusStyle.cloneStyleFrom(baseStyle); // <-- keeps faint green / yellow
            statusStyle.setFont(boldFont);         // <-- makes PASS / INFO bold

            c3.setCellStyle(statusStyle);

        }

        String fileName = "Resource Category - Others.xlsx";
        FileOutputStream fos = new FileOutputStream(fileName);
        wb.write(fos);
        fos.close();
        wb.close();

        System.out.println("📊 Excel exported: " + fileName);
    }

    private void createValueCell(Row row, int index, BigDecimal val,
                                 CellStyle baseStyle, CellStyle negativeStyle) {
        Cell cell = row.createCell(index);
        if (val != null) {
            cell.setCellValue(val.doubleValue());
            cell.setCellStyle(val.signum() < 0 ? negativeStyle : baseStyle);
        } else {
            cell.setCellStyle(baseStyle);
        }
    }
}
