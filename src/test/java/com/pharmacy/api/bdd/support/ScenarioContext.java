package com.pharmacy.api.bdd.support;

import com.pharmacy.api.client.ApiClient;
import com.pharmacy.api.client.TrafficLogFilter;
import com.pharmacy.api.services.DrugLabelService;
import com.pharmacy.api.services.NdcService;
import io.restassured.response.Response;

/** Per-scenario state injected into step classes by PicoContainer: services, the last response and remembered values. */
public class ScenarioContext {

    private final TrafficLogFilter traffic = new TrafficLogFilter();
    private final ApiClient client = new ApiClient(traffic);
    private final DrugLabelService labels = new DrugLabelService(client);
    private final NdcService ndc = new NdcService(client);
    private final com.pharmacy.api.services.AdverseEventService events = new com.pharmacy.api.services.AdverseEventService(client);
    private final com.pharmacy.api.services.RecallService recalls = new com.pharmacy.api.services.RecallService(client);

    public com.pharmacy.api.services.RecallService recalls() {
        return recalls;
    }

    public com.pharmacy.api.services.AdverseEventService events() {
        return events;
    }

    private Response lastResponse;
    private String productNdc;

    public TrafficLogFilter traffic() {
        return traffic;
    }

    public DrugLabelService labels() {
        return labels;
    }

    public NdcService ndc() {
        return ndc;
    }

    public Response lastResponse() {
        if (lastResponse == null) {
            throw new IllegalStateException("No request has been sent yet in this scenario");
        }
        return lastResponse;
    }

    public void lastResponse(Response response) {
        this.lastResponse = response;
    }

    public String productNdc() {
        if (productNdc == null) {
            throw new IllegalStateException("No product NDC has been remembered in this scenario");
        }
        return productNdc;
    }

    public void productNdc(String productNdc) {
        this.productNdc = productNdc;
    }
}
