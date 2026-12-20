package org.beerinfo.tests.brewery;

import org.beerinfo.api.BreweryApiRequests;
import io.qameta.allure.Allure;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.net.HttpURLConnection;

import static org.assertj.core.api.Assertions.assertThat;

@Story("Brewery_API")
@Tag("Brewery_API")
class GetAllBreweriesTest {

    @DisplayName("Verify response returns successful status for GET /breweries")
    @Test
    void checkGetAllBreweriesStatusCode() {
        var response = BreweryApiRequests.getBreweriesRequestReturnResponse();

        Allure.step("Check response status code", () ->
                assertThat(response.getStatusCode()).isEqualTo(HttpURLConnection.HTTP_OK));
    }
}