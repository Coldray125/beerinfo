package org.beerinfo.model.response.brewery;

import java.util.List;

public record BreweryErrorResponse(List<String> error) {
}