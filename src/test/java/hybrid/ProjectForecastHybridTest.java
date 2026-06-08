package hybrid;

import api.ProjectForecastApi;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import User.ProjectForecast_UITest;

public class ProjectForecastHybridTest
        extends ProjectForecast_UITest {

	@Test
	public void validateUsersAPI() {

	    Response response =
	            ProjectForecastApi.getUsers();

	    response.then().statusCode(200);

	    System.out.println(response.asPrettyString());
	}}
