package Admin;

import java.io.IOException;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import PageObjects.ADFLoginPage;
import Resources.BaseTest;

public class Operating_Companies extends BaseTest{
	@Test
	public void OpCo() throws IOException, InterruptedException
	{
		driver=initializeDriver();
		
		driver.get(prop.getProperty("URL"));
		
		ADFLoginPage lop=new ADFLoginPage(driver);
		lop.getAdminUserName().sendKeys(prop.getProperty("AdminUserName"));
		lop.getAdminPassword().sendKeys(prop.getProperty("AdminPassword"));
		lop.getAdminLogin().click();
		
		Thread.sleep(3000);
		
		
		WebDriverWait wt = new WebDriverWait(driver,Duration.ofSeconds(5));
		driver.findElement(By.cssSelector("[title=' Operating Companies']")).click();
		
		Thread.sleep(3000);
		WebElement edit= driver.findElement(By.cssSelector("[title='Edit']"));
				edit.click();
		
//		Thread.sleep(3000);
//		driver.findElement(By.cssSelector("[title='Add']")).click();
		
		Thread.sleep(1000);
		
		JavascriptExecutor js= (JavascriptExecutor)driver;
		js.executeScript("document.querySelector('.plan-card > div').scrollTop=1500");
		
		js.executeScript("document.querySelector('table tr:last-child input').value='Test OpCo'");
		
		Thread.sleep(3000);
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		WebElement saveButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[@class='text-right']/a[2]")));
		saveButton.click();
		Thread.sleep(5000);
		driver.quit();
	}

}
