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
    void addBeerResponseMatchesDbTest() {
        var response = BeerApiRequests.addBeerRequest(request);
        AddBeerResponse.BeerDetails addedBeer = response.beer();
        var beerEntity = BeerQuery.getBeerById(addedBeer.beerId());

        Allure.step("Check response message", () -> {
            assertThat(response.message()).isEqualTo("Beer added successfully.");
        });

        Allure.step("Verify beer data fields against database values", () -> assertSoftly(softly -> {
            softly.assertThat(beerEntity.getBeerId()).as("beer_id").isEqualTo(addedBeer.beerId());
            softly.assertThat(beerEntity.getAbv()).as("abv").isEqualByComparingTo(addedBeer.abv());
            softly.assertThat(beerEntity.getName()).as("name").isEqualTo(addedBeer.name());
            softly.assertThat(beerEntity.getIbuNumber()).as("ibu_number").isEqualTo(addedBeer.ibuNumber());
            softly.assertThat(beerEntity.getStyle()).as("style").isEqualTo(addedBeer.style());
            softly.assertThat(beerEntity.getBreweryId()).as("brewery_id").isEqualTo(addedBeer.breweryId());
            softly.assertThat(beerEntity.getOunces()).as("ounces").isEqualByComparingTo(addedBeer.ounces());
        }));
    }

    @DisplayName("Verify response message for POST /beer")
    @Test
    void addBeerStatusCodeTest() {
        var response = BeerApiRequests.addBeerRequestReturnResponse(request);

        Allure.step("Check response status code", () ->
                assertThat(response.getStatusCode()).as("status code").isEqualTo(SC_CREATED));
    }
}