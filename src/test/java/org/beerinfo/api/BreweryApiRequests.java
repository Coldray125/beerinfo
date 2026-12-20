package org.beerinfo.api;

import org.beerinfo.model.request.BreweryRequest;
import org.beerinfo.model.response.brewery.UpdateBreweryResponse;
import io.qameta.allure.Step;
import io.restassured.common.mapper.TypeRef;
import io.restassured.response.Response;

import java.util.List;

import static io.restassured.RestAssured.given;

public class BreweryApiRequests {
    @Step("Request to get all brewery records GET /breweries")
    public static List<?> getBreweriesRequest() {
        return given()
                .spec(ApiRequestSpecification.getRequestSpecification())
                .basePath("/breweries")
                .when()
                .get()
                .then()
                .extract()
                .body()
                .as(new TypeRef<>() {
                });
    }

    @Step("Request get all brewery records GET /breweries")
    public static Response getBreweriesRequestReturnResponse() {
        return given()
                .spec(ApiRequestSpecification.getRequestSpecification())
                .basePath("/breweries")
                .when()
                .get()
                .thenReturn();
    }

    @Step("Request update brewery record PUT /brewery/{breweryId}")
    public static UpdateBreweryResponse updateBreweryRequest(BreweryRequest breweryRequest, String breweryId) {
        return given()
                .spec(ApiRequestSpecification.putRequestSpecification())
                .queryParams("breweryId", breweryId)
                .body(breweryRequest)
                .basePath("/brewery")
                .when()
                .put()
                .thenReturn()
                .as(UpdateBreweryResponse.class);
    }

    @Step("Request update brewery record PUT /brewery/{breweryId}")
    public static Response updateBreweryReturnResponse(BreweryRequest breweryObject, String breweryId) {
        return given()
                .spec(ApiRequestSpecification.putRequestSpecification())
                .queryParam("breweryId", breweryId)
                .body(breweryObject)
                .basePath("/brewery")
                .when()
                .put("")
                .thenReturn();
    }
}