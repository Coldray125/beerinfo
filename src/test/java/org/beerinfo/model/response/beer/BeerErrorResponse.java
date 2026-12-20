package org.beerinfo.model.response.beer;

import java.util.List;

public record BeerErrorResponse(List<String> error) {
}