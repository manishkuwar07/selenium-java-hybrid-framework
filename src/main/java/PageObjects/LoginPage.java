package PageObjects;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class LoginPage {
	
	public WebDriver driver;
	public LoginPage(WebDriver driver)
	
	{
		this.driver=driver;
	}
	
	@FindBy(name="Username") WebElement userName;
	
	@FindBy(name="Password") WebElement Password;
	
	@FindBy(xpath="//*[@type='submit']") WebElement loginButton;
	
	@FindBy(xpath="//*[@ref='eInput'])[3]") WebElement ProName;
	
	@FindBy(xpath="//*[@ref='eInput'])[12]") WebElement ProNumber;
	
	public void loginToADF(String Uname,String Pass) throws InterruptedException
	
	{
		userName.sendKeys(Uname);
		Password.sendKeys(Pass);
		loginButton.click();
	
	}
	
	public void ADFPrograms(String ProgName , String ProgNumber)
	{
		try {
			Thread.sleep(2000);
		} catch (InterruptedException e) {
			
		}
		
		ProName.sendKeys(ProgName);
		ProNumber.sendKeys(ProgNumber);
	}

}
