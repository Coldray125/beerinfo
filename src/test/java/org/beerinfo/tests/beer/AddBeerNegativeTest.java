package org.beerinfo.tests.beer;

import org.beerinfo.api.BeerApiRequests;
import org.beerinfo.query.BreweryQuery;
import org.beerinfo.extension.annotation.beer.RandomBeerData;
import org.beerinfo.model.request.BeerRequest;
import org.beerinfo.model.response.beer.BeerErrorResponse;
import org.beerinfo.model.response.brewery.BreweryErrorResponse;
import io.qameta.allure.Allure;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.net.HttpURLConnection;

import static org.beerinfo.generator.RandomValueUtils.randomNegativeLong;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

@Story("Beer_API")
@Tag("Beer_API")
class AddBeerNegativeTest {

    @RandomBeerData
    private BeerRequest request;

    @DisplayName("Error: Blank Name in POST /beer")
    @Test
    void checkAddBeerErrorEmptyName() {
        request.setName("");
        var response = BeerApiRequests.addBeerRequestReturnResponse(request);

        Allure.step("Check response status code", () ->
                assertThat(response.getStatusCode()).isEqualTo(HttpURLConnection.HTTP_BAD_REQUEST));

        Allure.step("Check error message for blank name", () -> {
            BeerErrorResponse errorObject = response.as(BeerErrorResponse.class);
            assertThat(errorObject.error()).as("response errors array").isNotEmpty();
            assertThat(errorObject.error().getFirst()).isEqualTo("Name cannot be blank");
        });
    }

    @DisplayName("Error: Blank Style in POST /beer")
    @Test
    void checkAddBeerErrorEmptyStyle() {
        request.setStyle("");
        var response = BeerApiRequests.addBeerRequestReturnResponse(request);

        Allure.step("Check response status code", () ->
                assertThat(response.getStatusCode()).isEqualTo(HttpURLConnection.HTTP_BAD_REQUEST));

        Allure.step("Check error message for blank style", () -> {
            BeerErrorResponse errorObject = response.body().as(BeerErrorResponse.class);
            assertThat(errorObject.error()).as("response errors array").isNotEmpty();
            assertThat(errorObject.error().getFirst()).isEqualTo("Style cannot be blank");
        });
    }

    @DisplayName("Error: Missing BreweryId in POST /beer")
    @Test
    void checkAddBeerErrorEmptyBreweryId() {
        request.setBreweryId(null);
        var response = BeerApiRequests.addBeerRequestReturnResponse(request);

        Allure.step("Check response status code", () ->
                assertThat(response.getStatusCode()).isEqualTo(HttpURLConnection.HTTP_BAD_REQUEST));

        Allure.step("Check error message for missing breweryId", () -> {
            BeerErrorResponse errorObject = response.as(BeerErrorResponse.class);
            assertThat(errorObject.error()).as("response errors array").isNotEmpty();
            assertThat(errorObject.error().getFirst()).isEqualTo("BreweryId cannot be null");
        });
    }

    @DisplayName("Error: Negative BreweryId in POST /beer")
    @Test
    void checkAddBeerErrorNegativeNumbersBreweryId() {
        request.setBreweryId(randomNegativeLong(111111L, 999999L));
        var response = BeerApiRequests.addBeerRequestReturnResponse(request);

        Allure.step("Check response status code", () ->
                assertThat(response.getStatusCode()).isEqualTo(HttpURLConnection.HTTP_BAD_REQUEST));

        Allure.step("Check error message for negative breweryId", () -> {
            BeerErrorResponse errorObject = response.as(BeerErrorResponse.class);
            assertThat(errorObject.error()).as("response errors array").isNotEmpty();
            assertThat(errorObject.error().getFirst()).isEqualTo("BreweryId must be positive");
        });
    }

    @DisplayName("Error: Non-existent BreweryId in POST /beer")
    @Test
    void checkAddBeerErrorNonExistentBreweryId() {
        long nonExistentBreweryId = BreweryQuery.getMaxBreweryId() + 1000;
        request.setBreweryId(nonExistentBreweryId);

        var response = BeerApiRequests.addBeerRequestReturnResponse(request);

        Allure.step("Check response status code", () ->
                assertThat(response.getStatusCode()).as("status code").isEqualTo(HttpURLConnection.HTTP_NOT_FOUND));

        String expectedErrorText = "Wrong brewery id: %d, beer cannot be added."
                .formatted(nonExistentBreweryId);

        Allure.step("Check error message for non-existent breweryId", () -> {
            var responseError = response.as(BreweryErrorResponse.class).error().getFirst();
            assertThat(responseError).as("response errors array").isNotEmpty();
            assertThat(responseError).isEqualTo(expectedErrorText);
        });
    }

    @DisplayName("Verify multiple validation errors in POST /beer")
    @Test
    void checkAddBeerMultipleErrors() {
        request.setName("");
        request.setStyle("");
        request.setBreweryId(null);

        var response = BeerApiRequests.addBeerRequestReturnResponse(request);

        Allure.step("Check response status code", () ->
                assertThat(response.getStatusCode()).isEqualTo(HttpURLConnection.HTTP_BAD_REQUEST));

        BeerErrorResponse errorObject = response.as(BeerErrorResponse.class);

        Allure.step("Check multiple validation error messages", () -> assertSoftly(softly -> {
            softly.assertThat(errorObject.error().contains("Name cannot be blank")).isTrue();
            softly.assertThat(errorObject.error().contains("Style cannot be blank")).isTrue();
            softly.assertThat(errorObject.error().contains("BreweryId cannot be null")).isTrue();
        }));
    }
}