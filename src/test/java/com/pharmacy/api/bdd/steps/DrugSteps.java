package com.pharmacy.api.bdd.steps;

import com.pharmacy.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

public class DrugSteps {

    private final ScenarioContext ctx;

    public DrugSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I search drug labels by brand {string} with a limit of {int}")
    public void iSearchDrugLabelsByBrand(String brand, int limit) {
        ctx.lastResponse(ctx.labels().searchByBrand(brand, limit));
    }

    @When("I search drug labels by generic name {string} with a limit of {int}")
    public void iSearchDrugLabelsByGenericName(String generic, int limit) {
        ctx.lastResponse(ctx.labels().searchByGeneric(generic, limit));
    }

    @When("I count labels for brand {string} by route")
    public void iCountLabelsForBrandByRoute(String brand) {
        ctx.lastResponse(ctx.labels().countByRoute(brand));
    }

    @When("I search the NDC directory by brand {string} with a limit of {int}")
    public void iSearchTheNdcDirectoryByBrand(String brand, int limit) {
        ctx.lastResponse(ctx.ndc().byBrand(brand, limit));
    }

    @When("I search the NDC directory by generic name {string} with a limit of {int}")
    public void iSearchTheNdcDirectoryByGenericName(String generic, int limit) {
        ctx.lastResponse(ctx.ndc().byGeneric(generic, limit));
    }

    @When("I remember the first product NDC")
    public void iRememberTheFirstProductNdc() {
        ctx.productNdc(ctx.lastResponse().path("results[0].product_ndc"));
    }

    @When("I look up that product NDC")
    public void iLookUpThatProductNdc() {
        ctx.lastResponse(ctx.ndc().byProductNdc(ctx.productNdc()));
    }

    @When("I look up the product NDC {string}")
    public void iLookUpTheProductNdc(String ndc) {
        ctx.lastResponse(ctx.ndc().byProductNdc(ndc));
    }

    @Then("{int} results are returned")
    public void resultsAreReturned(int expected) {
        List<Object> results = ctx.lastResponse().path("results");
        assertEquals(results.size(), expected, "results in " + ctx.lastResponse().asString().substring(0, 200));
    }

    @Then("every result's brand name contains {string}")
    public void everyResultsBrandNameContains(String word) {
        List<List<String>> brands = ctx.lastResponse().path("results.openfda.brand_name");
        assertFalse(brands.isEmpty(), "No brand names");
        for (List<String> names : brands) {
            assertTrue(names.stream().anyMatch(n -> n.toUpperCase(Locale.ROOT).contains(word.toUpperCase(Locale.ROOT))), "Brand names " + names + " contain " + word);
        }
    }

    @Then("every result's generic name contains {string}")
    public void everyResultsGenericNameContains(String word) {
        Response r = ctx.lastResponse();
        List<Object> generics = r.path("results.openfda.generic_name");
        if (generics == null || generics.stream().allMatch(java.util.Objects::isNull)) {
            generics = r.path("results.generic_name");
        }
        assertFalse(generics.isEmpty(), "No generic names");
        for (Object g : generics) {
            assertTrue(String.valueOf(g).toUpperCase(Locale.ROOT).contains(word.toUpperCase(Locale.ROOT)), g + " contains " + word);
        }
    }

    @Then("the first label has the sections:")
    public void theFirstLabelHasTheSections(List<String> sections) {
        Map<String, Object> first = ctx.lastResponse().path("results[0]");
        for (String s : sections) {
            assertNotNull(first.get(s), "Section " + s + " present in " + first.keySet());
        }
    }

    @Then("the paging metadata shows limit {int}, skip {int} and more than {int} matches")
    public void thePagingMetadataShows(int limit, int skip, int min) {
        Response r = ctx.lastResponse();
        assertEquals((int) r.path("meta.results.limit"), limit);
        assertEquals((int) r.path("meta.results.skip"), skip);
        assertTrue((int) r.path("meta.results.total") > min, "total " + r.path("meta.results.total"));
    }

    @Then("the error code is {string}")
    public void theErrorCodeIs(String code) {
        assertEquals(ctx.lastResponse().path("error.code"), code, ctx.lastResponse().asString());
    }

    @Then("the route counts include {string}")
    public void theRouteCountsInclude(String route) {
        List<String> terms = ctx.lastResponse().path("results.term");
        assertTrue(terms.contains(route), "Routes: " + terms);
        int count = ctx.lastResponse().path("results.find { it.term == '" + route + "' }.count");
        assertTrue(count > 0, "Count for " + route);
    }

    @Then("every product NDC has the form labeler-product")
    public void everyProductNdcHasTheFormLabelerProduct() {
        List<String> ndcs = ctx.lastResponse().path("results.product_ndc");
        assertFalse(ndcs.isEmpty(), "No NDCs");
        for (String n : ndcs) {
            assertTrue(n.matches("\\d{4,5}-\\d{3,4}"), "NDC format: " + n);
        }
    }

    @Then("every product has a dosage form and a route")
    public void everyProductHasADosageFormAndARoute() {
        List<Map<String, Object>> results = ctx.lastResponse().path("results");
        for (Map<String, Object> p : results) {
            assertTrue(p.get("dosage_form") != null && !String.valueOf(p.get("dosage_form")).isBlank(), "dosage_form of " + p.get("product_ndc"));
            assertNotNull(p.get("route"), "route of " + p.get("product_ndc"));
        }
    }

    @Then("the single product returned is that NDC")
    public void theSingleProductReturnedIsThatNdc() {
        List<String> ndcs = ctx.lastResponse().path("results.product_ndc");
        assertEquals(ndcs, List.of(ctx.productNdc()));
    }
}
