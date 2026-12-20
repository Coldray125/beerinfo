package org.beerinfo.generator;

import org.beerinfo.model.request.BreweryRequest;
import io.qameta.allure.Step;
import org.beerinfo.data.entity.BreweryEntity;

import static org.beerinfo.generator.RandomValueUtils.*;

public class BreweryObjectGenerator {

    @Step("Generate Beer object with random properties")
    public static BreweryEntity generateRandomBreweryEntity() {
        return BreweryEntity.builder()
                .name(randomBeerName())
                .city(randomCity())
                .state(randomState())
                .country(randomValidCountry())
                .build();
    }

    @Step("Generate Brewery object with random properties")
    public static BreweryRequest generateRandomBreweryRequest() {
        return BreweryRequest.builder()
                .name(randomBeerName())
                .city(randomCity())
                .state(randomState())
                .country(randomValidCountry())
                .build();
    }
}