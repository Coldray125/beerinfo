package org.beerinfo.tests.beer;

import org.beerinfo.api.BeerApiRequests;
import org.beerinfo.query.BeerQuery;
import org.beerinfo.extension.annotation.beer.RandomBeerData;
import org.beerinfo.model.request.BeerRequest;
import org.beerinfo.model.response.beer.UpdateBeerResponse;
import io.qameta.allure.Allure;
import io.qameta.allure.Story;
import org.beerinfo.data.dto.api.beer.GetBeerResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

@Story("Beer_API")
@Tag("Beer_API")
class UpdateBeerPositiveTest {
    private String beerId;

    @RandomBeerData
    private BeerRequest request;

    @BeforeEach
    void createBeerEntityInDB() {
        GetBeerResponseDTO entity = BeerQuery.addRandomBeerReturnDTO();
        beerId = String.valueOf(entity.beerId());
    }

    @DisplayName("Verify response for PUT /beer/{id}")
    @Test
    void updateBeerResponseTest() {
        UpdateBeerResponse response = BeerApiRequests.updateBeerRequest(request, beerId);
        UpdateBeerResponse.BeerDetails updatedBeer = response.beer();
        String expectedMessage = String.format("Beer with id: %s was updated.", beerId);

        assertSoftly(softly -> {
            Allure.step("Check response message", () ->
                    softly.assertThat(response.message()).as("message").isEqualTo(expectedMessage));

            Allure.step("Check response fields against request values", () -> {
                softly.assertThat(updatedBeer.abv()).as("abv").isEqualByComparingTo(request.getAbv());
                softly.assertThat(updatedBeer.name()).as("name").isEqualTo(request.getName());
                softly.assertThat(updatedBeer.ibuNumber()).as("ibu_number").isEqualTo(request.getIbuNumber());
                softly.assertThat(updatedBeer.style()).as("style").isEqualTo(request.getStyle());
                softly.assertThat(updatedBeer.breweryId()).as("brewery_id").isEqualTo(request.getBreweryId());
                softly.assertThat(updatedBeer.ounces()).as("ounces").isEqualByComparingTo(request.getOunces());
            });
        });
    }

    @DisplayName("Verify data in response against database for PUT /beer/{id}")
    @Test
    void updateBeerPersistsToDbTest() {
        UpdateBeerResponse fullResponse = BeerApiRequests.updateBeerRequest(request, beerId);
        UpdateBeerResponse.BeerDetails response = fullResponse.beer();

        var beerEntity = BeerQuery.getBeerById(Long.parseLong(beerId));

        Allure.step("Check response fields match database values", () -> assertSoftly(softly -> {
            softly.assertThat(fullResponse.message()).as("beer_id").contains(String.valueOf(beerEntity.getBeerId()));
            softly.assertThat(response.abv()).as("abv").isEqualByComparingTo(beerEntity.getAbv());
            softly.assertThat(response.name()).as("name").isEqualTo(beerEntity.getName());
            softly.assertThat(response.ibuNumber()).as("ibu_number").isEqualTo(beerEntity.getIbuNumber());
            softly.assertThat(response.style()).as("style").isEqualTo(beerEntity.getStyle());
            softly.assertThat(response.breweryId()).as("brewery_id").isEqualTo(beerEntity.getBreweryId());
            softly.assertThat(response.ounces()).as("ounces").isEqualByComparingTo(beerEntity.getOunces());
        }));
    }
}