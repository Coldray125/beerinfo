package org.beerinfo.tests.brewery;

import org.beerinfo.api.BreweryApiRequests;
import org.beerinfo.query.BreweryQuery;
import org.beerinfo.extension.annotation.brewery.RandomBreweryData;
import org.beerinfo.model.request.BreweryRequest;
import org.beerinfo.model.response.brewery.UpdateBreweryResponse;
import io.qameta.allure.Allure;
import io.qameta.allure.Story;
import org.beerinfo.data.dto.api.brewery.GetBreweryResponseDTO;
import org.beerinfo.enums.SupportedCountry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

@Story("Brewery_API")
@Tag("Brewery_API")
class UpdateBreweryPositiveTest {

    private long breweryId;

    @RandomBreweryData
    private BreweryRequest request;

    @BeforeEach
    void createBeerEntityInDB() {
        breweryId = BreweryQuery.addRandomBreweryReturnId();
    }

    @DisplayName("PUT /brewery/{id} returns success message and updated brewery")
    @Test
    void updateBreweryResponseTest() {
        UpdateBreweryResponse response = BreweryApiRequests.updateBreweryRequest(request, String.valueOf(breweryId));
        UpdateBreweryResponse.BreweryDetails updatedBrewery = response.brewery();
        String expectedMessage = String.format("Brewery with id: %s was updated.", breweryId);

        assertSoftly(softly -> {
            Allure.step("Check response message", () ->
                    softly.assertThat(response.message()).as("message").isEqualTo(expectedMessage));

            Allure.step("Check response fields against request values", () -> {
                softly.assertThat(updatedBrewery.name()).as("name").isEqualTo(request.getName());
                softly.assertThat(updatedBrewery.city()).as("city").isEqualTo(request.getCity());
                softly.assertThat(updatedBrewery.state()).as("state").isEqualTo(request.getState());
                softly.assertThat(updatedBrewery.country()).as("country").isEqualTo(request.getCountry());
            });
        });
    }

    @DisplayName("Verify database data update with valid country for PUT /brewery/{breweryId}")
    @ParameterizedTest
    @EnumSource(SupportedCountry.class)
    void updateBreweryPersistsToDbTest(SupportedCountry country) {
        request.setCountry(country.getCountryName());
        var fullResponse = BreweryApiRequests.updateBreweryRequest(request, String.valueOf(breweryId));
        UpdateBreweryResponse.BreweryDetails updateResponse = fullResponse.brewery();

        GetBreweryResponseDTO entity = BreweryQuery.getBreweryById(breweryId);

        Allure.step("Check response fields match database values", () -> assertSoftly(softly -> {
            softly.assertThat(updateResponse.name()).as("name").isEqualTo(entity.name());
            softly.assertThat(updateResponse.city()).as("city").isEqualTo(entity.city());
            softly.assertThat(updateResponse.state()).as("state").isEqualTo(entity.state());
            softly.assertThat(updateResponse.country()).as("country").isEqualTo(entity.country());
        }));
    }
}