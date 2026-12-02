package com.pharmacy.api.bdd.hooks;

import com.pharmacy.api.ai.AiAssistant;
import com.pharmacy.api.ai.FailureTriage;
import com.pharmacy.api.ai.SelfHealingFields;
import com.pharmacy.api.bdd.support.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

/** Attaches the HTTP transcript, the self-healing log and (on failure) the AI triage to every scenario. */
public class Hooks {

    private final ScenarioContext ctx;

    public Hooks(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Before
    public void resetAi() {
        SelfHealingFields.reset();
    }

    @After
    public void attachReports(Scenario scenario) {
        String transcript = ctx.traffic().transcript();
        if (!transcript.isEmpty()) {
            scenario.attach(transcript, "text/plain", "http-transcript");
        }
        if (!SelfHealingFields.events().isEmpty()) {
            StringBuilder healLog = new StringBuilder("Self-healed response field paths in this scenario:\n");
            SelfHealingFields.events().forEach(e -> healLog.append("- ").append(e.describe()).append('\n'));
            scenario.attach(healLog.toString(), "text/plain", "Self-healing log");
        }
        if (scenario.isFailed()) {
            String error = scenario.getStatus() + " in \"" + scenario.getName() + "\"";
            scenario.attach(FailureTriage.diagnose(scenario.getName(), error, transcript), "text/markdown", "Failure triage");
        }
        scenario.log(AiAssistant.get().usageSummary());
    }
}
