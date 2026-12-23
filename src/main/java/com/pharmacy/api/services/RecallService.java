package com.pharmacy.api.services;

import com.pharmacy.api.client.ApiClient;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/** openFDA drug enforcement reports (recalls): /drug/enforcement.json. */
public class RecallService {

    private static final String PATH = "/drug/enforcement.json";
    private final ApiClient client;

    public RecallService(ApiClient client) {
        this.client = client;
    }

    public Response search(String query, int limit) {
        return given().spec(client.spec()).queryParam("search", query).queryParam("limit", limit).get(PATH);
    }

    public Response searchSorted(String query, String sort, int limit) {
        return given().spec(client.spec()).queryParam("search", query).queryParam("sort", sort).queryParam("limit", limit).get(PATH);
    }

    /** Counts all recalls by an exact field, e.g. classification or status. */
    public Response countBy(String field) {
        return given().spec(client.spec()).queryParam("count", field + ".exact").get(PATH);
    }
}
