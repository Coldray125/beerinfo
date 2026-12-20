package org.beerinfo.tests.beer;

import org.beerinfo.api.BeerApiRequests;
import org.beerinfo.query.BeerQuery;
import org.beerinfo.extension.annotation.beer.RandomBeerData;
import org.beerinfo.model.request.BeerRequest;
import org.beerinfo.model.response.beer.AddBeerResponse;
import io.qameta.allure.Allure;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static jakarta.servlet.http.HttpServletResponse.SC_CREATED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

@Story("Beer_API")
@Tag("Beer_API")
class AddBeerPositiveTest {

    @RandomBeerData
    private BeerRequest request;

    @DisplayName("Verify response data for POST /beer")
    @Test
    void checkAddBeerWriteInDatabase() {
        var fullResponse = BeerApiRequests.addBeerRequest(request);
        AddBeerResponse.BeerDetails responseObject = fullResponse.beer();
        var beerEntity = BeerQuery.getBeerById(responseObject.beerId());

        Allure.step("Verify fullResponse fields against database values", () -> assertSoftly(softly -> {
            softly.assertThat(beerEntity.getBeerId()).as("beer_id").isEqualTo(responseObject.beerId());
            softly.assertThat(beerEntity.getAbv()).as("abv").isEqualByComparingTo(responseObject.abv());
            softly.assertThat(beerEntity.getName()).as("name").isEqualTo(responseObject.name());
            softly.assertThat(beerEntity.getIbuNumber()).as("ibu_number").isEqualTo(responseObject.ibuNumber());
            softly.assertThat(beerEntity.getStyle()).as("style").isEqualTo(responseObject.style());
            softly.assertThat(beerEntity.getBreweryId()).as("brewery_id").isEqualTo(responseObject.breweryId());
            softly.assertThat(beerEntity.getOunces()).as("ounces").isEqualByComparingTo(responseObject.ounces());
        }));
    }

    @DisplayName("Verify response message for POST /beer")
    @Test
    void checkAddBeerResponseText() {
        var response = BeerApiRequests.addBeerRequestReturnResponse(request);

        Allure.step("Check response status code", () ->
                assertThat(response.getStatusCode()).as("status code").isEqualTo(SC_CREATED));

        Allure.step("Check response message", () -> {
            String responseText = response.as(AddBeerResponse.class).message();
            assertThat(responseText).isEqualTo("Beer added successfully.");
        });
    }
}