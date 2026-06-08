package api;

import static io.restassured.RestAssured.given;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class ProjectForecastApi {

	public static Response getUsers() {

	    return given()
	            .baseUri("https://dummyjson.com")
	            .contentType(ContentType.JSON)
	        .when()
	            .get("/users");
	}    
}
