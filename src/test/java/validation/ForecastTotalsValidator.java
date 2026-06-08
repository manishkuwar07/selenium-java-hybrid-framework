package validation;

import io.restassured.response.Response;
import org.testng.Assert;

import java.util.List;

public class ForecastTotalsValidator {

    public static void validateColumn(
            Response response,
            String columnKey) {

        List<Float> gridValues =
            response.jsonPath()
                .getList("data.rows." + columnKey, Float.class);

        Float total =
            response.jsonPath()
                .getFloat("data.bottomTotals." + columnKey);

        float sum = 0;
        for (Float v : gridValues) {
            if (v != null) sum += v;
        }

        Assert.assertEquals(
            sum, total, 0.01,
            "Mismatch in column: " + columnKey
        );
    }
}
