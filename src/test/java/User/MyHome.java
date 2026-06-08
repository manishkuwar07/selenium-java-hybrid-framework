package User;

import java.io.IOException;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import PageObjects.ADFLoginPage;
import Resources.BaseTest;

public class MyHome extends BaseTest{
	@Test
	public void userHome() throws IOException, InterruptedException
	{
		driver=initializeDriver();
		
		driver.get(prop.getProperty("URL"));
		
		ADFLoginPage lop=new ADFLoginPage(driver);
		lop.getUser1UName().sendKeys(prop.getProperty("User1UName"));
		lop.getUser1Password().sendKeys(prop.getProperty("User1Pass"));
		lop.getUser1Login().click();
		
		Thread.sleep(3000);
		WebDriverWait wt=new WebDriverWait(driver,Duration.ofSeconds(15));
		driver.findElement(By.id("11")).click();
		
		Thread.sleep(3000);
		WebDriverWait wt1=new WebDriverWait(driver,Duration.ofSeconds(15));
		driver.findElement(By.id("2")).click();
		
		Thread.sleep(3000);
		WebDriverWait wt2=new WebDriverWait(driver,Duration.ofSeconds(15));
		driver.findElement(By.id("226")).click();
		
		Thread.sleep(3000);
		WebDriverWait wt3=new WebDriverWait(driver,Duration.ofSeconds(15));
		driver.findElement(By.id("227")).click();
		
		Thread.sleep(3000);
		WebDriverWait wt4=new WebDriverWait(driver,Duration.ofSeconds(15));
		driver.findElement(By.id("286")).click();
		
		Thread.sleep(3000);
		WebDriverWait wt5=new WebDriverWait(driver,Duration.ofSeconds(15));
		driver.findElement(By.id("9")).click();
		
		Thread.sleep(3000);
		WebDriverWait wt6=new WebDriverWait(driver,Duration.ofSeconds(15));
		driver.findElement(By.cssSelector("[class*='md-18']")).click();
		
		Thread.sleep(5000);
		driver.findElement(By.xpath("(//*[@aria-label='Project Name - 11 Filter Input'])[1]")).sendKeys("CV3.2 ");
		
		Thread.sleep(3000);
		WebDriverWait wt7=new WebDriverWait(driver,Duration.ofSeconds(15));
		driver.findElement(By.xpath("(//*[@col-id='project_Name'])[2]")).click();
		
		WebDriverWait wt8=new WebDriverWait(driver,Duration.ofSeconds(15));
		driver.findElement(By.cssSelector("[title='Forecast mode']")).click();
	}

}
