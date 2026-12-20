package org.beerinfo.tests.beer;

import org.beerinfo.api.BeerApiRequests;
import org.beerinfo.query.BeerQuery;
import org.beerinfo.model.response.beer.BeerErrorResponse;
import org.beerinfo.generator.RandomValueUtils;
import io.qameta.allure.Allure;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.net.HttpURLConnection;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@Story("Beer_API")
@Tag("Beer_API")
class GetBeerByIdNegativeTest {

    @DisplayName("Error: Retrieve Nonexistent Beer by ID in GET /beer/(beerId)")
    @Test
    void checkBeerByIdWrongIdResponseMessage() {
        long lastBeerId = BeerQuery.getMaxBeerId() + 1000;
        var response = BeerApiRequests.getBeerByIdRequestReturnResponse(String.valueOf(lastBeerId));

        Allure.step("Check response status code", () ->
                assertThat(response.getStatusCode()).isEqualTo(HttpURLConnection.HTTP_NOT_FOUND));

        Allure.step("Check error message for nonexistent ID", () -> {
            String actualResponse = response.as(BeerErrorResponse.class).error().getFirst();
            String expectedResponse = "Beer with id: " + (lastBeerId) + " not found";
            assertThat(actualResponse).isEqualTo(expectedResponse);
        });
    }

    static private Stream<Arguments> nonValidIdProvider() {
        return Stream.of(
                Arguments.of("", "Missing 'beerId' query parameter"),
                Arguments.of("null", "Invalid Beer ID format. Only numeric values are allowed."),
                Arguments.of(RandomValueUtils.randomBeerName(), "Invalid Beer ID format. Only numeric values are allowed."));
    }

    @DisplayName("Error: Retrieve Beer with Invalid ID Format in GET /beer/(beerId)")
    @ParameterizedTest(name = "Invalid beerId: {0} -> expected response: {1}")
    @MethodSource("nonValidIdProvider")
    void checkBeerByIdWrongFormatIdResponseMessage(String beerId, String expectedResponse) {
        Response response = BeerApiRequests.getBeerByIdRequestReturnResponse(beerId);

        Allure.step("Check response status code", () ->
                assertThat(response.getStatusCode()).isEqualTo(HttpURLConnection.HTTP_BAD_REQUEST));

        Allure.step("Check error message for invalid ID format", () -> {
            String actualResponse = response.as(BeerErrorResponse.class).error().getFirst();
            assertThat(actualResponse).isEqualTo(expectedResponse);
        });
    }
}