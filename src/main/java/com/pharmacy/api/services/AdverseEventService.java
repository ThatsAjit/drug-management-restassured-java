package com.pharmacy.api.services;

import com.pharmacy.api.client.ApiClient;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/** openFDA adverse event reports (https://open.fda.gov/apis/drug/event/): FAERS safety reports searched by drug. */
public class AdverseEventService {

    private final ApiClient client;

    public AdverseEventService(ApiClient client) {
        this.client = client;
    }

    /** Reports that mention the drug as a medicinal product. */
    public Response reportsFor(String drug, int limit) {
        return given().spec(client.spec()).queryParam("search", "patient.drug.medicinalproduct:" + drug).queryParam("limit", limit).get("/drug/event.json");
    }

    /** Serious reports only (serious:1). */
    public Response seriousReportsFor(String drug, int limit) {
        return given().spec(client.spec()).queryParam("search", "patient.drug.medicinalproduct:" + drug + " AND serious:1").queryParam("limit", limit).get("/drug/event.json");
    }

    /** Counts of reports by reported reaction (MedDRA preferred term). */
    public Response countReactionsFor(String drug) {
        return given().spec(client.spec()).queryParam("search", "patient.drug.medicinalproduct:" + drug).queryParam("count", "patient.reaction.reactionmeddrapt.exact").get("/drug/event.json");
    }
}
