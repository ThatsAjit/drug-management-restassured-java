package com.pharmacy.api.services;

import com.pharmacy.api.client.ApiClient;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * openFDA drug label endpoint (https://open.fda.gov/apis/drug/label/): structured product labels, searched
 * with the openFDA query syntax. No API key is needed for the request rates of a test suite.
 */
public class DrugLabelService {

    private final ApiClient client;

    public DrugLabelService(ApiClient client) {
        this.client = client;
    }

    /** Labels whose brand name contains the word, e.g. "ibuprofen". */
    public Response searchByBrand(String brand, int limit) {
        return search("openfda.brand_name:" + brand, limit, 0);
    }

    /** Labels whose generic name contains the word, e.g. "metformin". */
    public Response searchByGeneric(String generic, int limit) {
        return search("openfda.generic_name:" + generic, limit, 0);
    }

    /** Raw openFDA search with paging. */
    public Response search(String query, int limit, int skip) {
        return given().spec(client.spec()).queryParam("search", query).queryParam("limit", limit).queryParam("skip", skip).get("/drug/label.json");
    }

    /** Counts labels for a brand by route of administration (openFDA count= syntax). */
    public Response countByRoute(String brand) {
        return given().spec(client.spec()).queryParam("search", "openfda.brand_name:" + brand).queryParam("count", "openfda.route.exact").get("/drug/label.json");
    }
}
