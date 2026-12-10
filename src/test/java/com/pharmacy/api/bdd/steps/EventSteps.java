package com.pharmacy.api.bdd.steps;

import com.pharmacy.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

public class EventSteps {

    private final ScenarioContext ctx;

    public EventSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I fetch adverse event reports for {string} with a limit of {int}")
    public void iFetchAdverseEventReportsFor(String drug, int limit) {
        ctx.lastResponse(ctx.events().reportsFor(drug, limit));
    }

    @When("I fetch serious adverse event reports for {string} with a limit of {int}")
    public void iFetchSeriousAdverseEventReportsFor(String drug, int limit) {
        ctx.lastResponse(ctx.events().seriousReportsFor(drug, limit));
    }

    @When("I count adverse event reports for {string} by reaction")
    public void iCountAdverseEventReportsForByReaction(String drug) {
        ctx.lastResponse(ctx.events().countReactionsFor(drug));
    }

    @Then("the count results are sorted by count, highest first")
    public void theCountResultsAreSortedByCountHighestFirst() {
        List<Integer> counts = ctx.lastResponse().path("results.count");
        assertFalse(counts.isEmpty(), "No count results");
        for (int i = 1; i < counts.size(); i++) {
            assertTrue(counts.get(i - 1) >= counts.get(i), "Counts not descending at " + i + ": " + counts);
        }
    }

    @Then("every count result has a term and a positive count")
    public void everyCountResultHasATermAndAPositiveCount() {
        List<Map<String, Object>> results = ctx.lastResponse().path("results");
        for (Map<String, Object> r : results) {
            assertTrue(r.get("term") != null && !String.valueOf(r.get("term")).isBlank(), "term in " + r);
            assertTrue(((Number) r.get("count")).intValue() > 0, "count in " + r);
        }
    }

    @Then("the first report has a receive date and at least one reaction")
    public void theFirstReportHasAReceiveDateAndAtLeastOneReaction() {
        Response r = ctx.lastResponse();
        String date = r.path("results[0].receivedate");
        assertNotNull(date, "receivedate");
        assertTrue(date.matches("\\d{8}"), "receivedate format: " + date);
        List<Map<String, Object>> reactions = r.path("results[0].patient.reaction");
        assertFalse(reactions.isEmpty(), "No reactions");
        for (Map<String, Object> reaction : reactions) {
            assertNotNull(reaction.get("reactionmeddrapt"), "reactionmeddrapt in " + reaction);
        }
    }

    @Then("every report is flagged serious")
    public void everyReportIsFlaggedSerious() {
        List<String> serious = ctx.lastResponse().path("results.serious");
        assertFalse(serious.isEmpty(), "No reports");
        for (String s : serious) {
            assertEquals(s, "1");
        }
    }

    @Then("every report names {string} among its drugs")
    public void everyReportNamesAmongItsDrugs(String drug) {
        List<List<String>> products = ctx.lastResponse().path("results.patient.drug.medicinalproduct");
        for (List<String> names : products) {
            assertTrue(names.stream().anyMatch(n -> n != null && n.toUpperCase().contains(drug.toUpperCase())), drug + " in " + names);
        }
    }
}
