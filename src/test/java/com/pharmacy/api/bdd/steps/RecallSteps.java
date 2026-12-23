package com.pharmacy.api.bdd.steps;

import com.pharmacy.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/** Drug recalls (openFDA enforcement reports): searching, counting, date windows and sorting. */
public class RecallSteps {

    private final ScenarioContext ctx;

    public RecallSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I search drug recalls for classification {string} with a limit of {int}")
    public void iSearchDrugRecallsForClassification(String classification, int limit) {
        ctx.lastResponse(ctx.recalls().search("classification:\"" + classification + "\"", limit));
    }

    @When("I search drug recalls for classification {string} and status {string} with a limit of {int}")
    public void iSearchDrugRecallsForClassificationAndStatus(String classification, String status, int limit) {
        ctx.lastResponse(ctx.recalls().search("classification:\"" + classification + "\" AND status:\"" + status + "\"", limit));
    }

    @When("I search drug recalls reported between {string} and {string} with a limit of {int}")
    public void iSearchDrugRecallsReportedBetween(String from, String to, int limit) {
        ctx.lastResponse(ctx.recalls().search("report_date:[" + from + " TO " + to + "]", limit));
    }

    @When("I search drug recalls for classification {string} newest first with a limit of {int}")
    public void iSearchDrugRecallsNewestFirst(String classification, int limit) {
        ctx.lastResponse(ctx.recalls().searchSorted("classification:\"" + classification + "\"", "report_date:desc", limit));
    }

    @When("I look up the drug recall {string}")
    public void iLookUpTheDrugRecall(String recallNumber) {
        ctx.lastResponse(ctx.recalls().search("recall_number:\"" + recallNumber + "\"", 1));
    }

    @When("I search drug recalls by the recalling firm {string}")
    public void iSearchDrugRecallsByTheRecallingFirm(String firm) {
        ctx.lastResponse(ctx.recalls().search("recalling_firm:\"" + firm + "\"", 1));
    }

    @When("I count drug recalls by {string}")
    public void iCountDrugRecallsBy(String field) {
        ctx.lastResponse(ctx.recalls().countBy(field));
    }

    private List<String> field(String name) {
        List<String> values = ctx.lastResponse().path("results." + name);
        assertFalse(values.isEmpty(), "No recalls returned");
        return values;
    }

    @Then("every recall has the classification {string}")
    public void everyRecallHasTheClassification(String classification) {
        field("classification").forEach(c -> assertEquals(c, classification, "classification"));
    }

    @Then("every recall has the status {string}")
    public void everyRecallHasTheStatus(String status) {
        field("status").forEach(s -> assertEquals(s, status, "status"));
    }

    @Then("every recall number has the form D-nnnn-yyyy")
    public void everyRecallNumberHasTheForm() {
        field("recall_number").forEach(n -> assertTrue(n.matches("D-\\d{3,5}-\\d{4}"), "recall_number " + n));
    }

    @Then("every recall was reported between {string} and {string}")
    public void everyRecallWasReportedBetween(String from, String to) {
        for (String date : field("report_date")) {
            assertTrue(date.compareTo(from) >= 0 && date.compareTo(to) <= 0, "report_date " + date + " outside " + from + "-" + to);
        }
    }

    @Then("the recalls are ordered by report date, newest first")
    public void theRecallsAreOrderedByReportDateNewestFirst() {
        List<String> dates = field("report_date");
        List<String> sorted = new ArrayList<>(dates);
        sorted.sort(Comparator.reverseOrder());
        assertEquals(dates, sorted, "Report dates");
    }

    @Then("the count terms include:")
    public void theCountTermsInclude(List<String> terms) {
        List<String> actual = ctx.lastResponse().path("results.term");
        assertTrue(actual.containsAll(terms), "Count terms " + actual);
    }
}
