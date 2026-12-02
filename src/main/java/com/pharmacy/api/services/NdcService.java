package com.pharmacy.api.services;

import com.pharmacy.api.client.ApiClient;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/** openFDA National Drug Code directory (https://open.fda.gov/apis/drug/ndc/): one record per marketed product. */
public class NdcService {

    private final ApiClient client;

    public NdcService(ApiClient client) {
        this.client = client;
    }

    public Response byBrand(String brand, int limit) {
        return given().spec(client.spec()).queryParam("search", "brand_name:" + brand).queryParam("limit", limit).get("/drug/ndc.json");
    }

    public Response byGeneric(String generic, int limit) {
        return given().spec(client.spec()).queryParam("search", "generic_name:" + generic).queryParam("limit", limit).get("/drug/ndc.json");
    }

    /** Exact lookup of one product by its product NDC, e.g. 50090-7320. */
    public Response byProductNdc(String productNdc) {
        return given().spec(client.spec()).queryParam("search", "product_ndc:\"" + productNdc + "\"").get("/drug/ndc.json");
    }
}
