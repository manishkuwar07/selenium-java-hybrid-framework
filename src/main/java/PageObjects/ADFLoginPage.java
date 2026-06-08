package PageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class ADFLoginPage {

	WebDriver driver;
	// For Admin Login

	By AdminUName = By.name("Username");
	By AdminPass = By.name("Password");
	By AdminLogin=By.cssSelector("[type='submit']");

	// For TestUser 1

	By User1Uname = By.name("Username");
	By User1Pass = By.name("Password");
	By User1Login=By.cssSelector("[type='submit']");
	// For Manish User

	By User2UName = By.name("Username");
	By User2Pass = By.name("Password");
	By User2Login=By.cssSelector("[type='submit']");
	public ADFLoginPage(WebDriver driver) 
	{
		this.driver = driver;
	}

	public WebElement getAdminUserName() 
	{
		return driver.findElement(AdminUName);
	}

	public WebElement getAdminPassword()

	{
		return driver.findElement(AdminPass);
	}
	
	public WebElement getAdminLogin()
	{
		return driver.findElement(AdminLogin);
	}

	public WebElement getUser1UName() 
	{
		return driver.findElement(User1Uname);
	}
	
	public WebElement getUser1Password()
	
	{
		return driver.findElement(User1Pass);
	}
	
	public WebElement getUser1Login()
	{
		return driver.findElement(User1Login);
	}
	
	public WebElement getUser2UName()
	{
		return driver.findElement(User2UName);
	}
	
	public WebElement getUser2Password()
	
	{
		return driver.findElement(User2Pass);
	}
	
	public WebElement getUser2Login()
	{
		return driver.findElement(User2Login);
	}
	
}
