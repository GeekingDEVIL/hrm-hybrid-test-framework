package com.orangehrm.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * Cucumber + TestNG runner. Scenarios run in parallel through the data provider;
 * the thread count comes from {@code -Dthreads} (see pom.xml / testng.xml).
 * Filter with {@code -Dcucumber.tags="@smoke"}; the property name {@code cucumber.filter.tags}
 * is also honoured directly by Cucumber.
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.orangehrm.stepdefinitions", "com.orangehrm.hooks"},
        plugin = {
                "pretty",
                "summary",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json",
                "junit:target/cucumber-reports/cucumber.xml",
                "rerun:target/cucumber-reports/rerun.txt",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        },
        monochrome = true,
        publish = false
)
public class TestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
