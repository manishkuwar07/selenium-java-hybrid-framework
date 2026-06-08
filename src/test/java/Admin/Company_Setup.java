package Admin;

import java.io.IOException;

import org.openqa.selenium.By;
import org.testng.annotations.Test;

import PageObjects.ADFLoginPage;
import Resources.BaseTest;

public class Company_Setup extends BaseTest{
	@Test
	public void companySetup() throws IOException, InterruptedException
	{
		driver=initializeDriver();
		
		driver.get(prop.getProperty("URL"));
		
		ADFLoginPage lop=new ADFLoginPage(driver);
		lop.getAdminUserName().sendKeys(prop.getProperty("AdminUserName"));
		lop.getAdminPassword().sendKeys(prop.getProperty("AdminPassword"));
		lop.getAdminLogin().click();
		
		Thread.sleep(3000);
		
		driver.findElement(By.cssSelector("[title='Edit']")).click();
		
		Thread.sleep(1000);
		driver.findElement(By.name("Name")).clear();
		Thread.sleep(1000);
		driver.findElement(By.name("Name")).sendKeys("4C Innovations");

//		Thread.sleep(1000);
//		driver.findElement(By.name("Website")).clear();
//		Thread.sleep(1000);
//		driver.findElement(By.name("Website")).sendKeys("https://www.4cinnovations.com");

		Thread.sleep(1000);
		driver.findElement(By.name("address")).clear();
		Thread.sleep(1000);
		driver.findElement(By.name("address")).sendKeys("1635 Village Center Circle, Suite 120");

		Thread.sleep(1000);
		driver.findElement(By.name("City")).clear();
		Thread.sleep(1000);
		driver.findElement(By.name("City")).sendKeys("Las Vegas");

		Thread.sleep(1000);
		driver.findElement(By.name("State")).clear();
		Thread.sleep(1000);
		driver.findElement(By.name("State")).sendKeys("NV");

		Thread.sleep(1000);
		driver.findElement(By.name("zip")).clear();
		Thread.sleep(1000);
		driver.findElement(By.name("zip")).sendKeys("89134");

		Thread.sleep(1000);
		driver.findElement(By.name("phone")).clear();
		Thread.sleep(1000);
		driver.findElement(By.name("phone")).sendKeys("(800) 555-1234");

		Thread.sleep(1000);
		driver.findElement(By.name("phone2")).clear();
		Thread.sleep(1000);
		driver.findElement(By.name("phone2")).sendKeys("(888) 555-1234");
		
		Thread.sleep(3000);
		
		driver.findElement(By.cssSelector("[title='Save']")).click();
		Thread.sleep(2000);
		System.out.println(driver.findElement(By.cssSelector("[class='col-xl-3 col-lg-4']")).getText());
		
		driver.close();
	}


}
