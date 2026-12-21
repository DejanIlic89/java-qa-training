package com.qa.bdd.runners;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

import org.junit.platform.suite.api.*;

@Suite(failIfNoTests = false)
@IncludeEngines("cucumber")
@SelectPackages("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.qa.bdd.steps,com.qa.bdd.hooks")
@ConfigurationParameter(
        key = PLUGIN_PROPERTY_NAME,
        value =
                "pretty,json:target/cucumber.json,html:target/cucumber-report.html,io.qameta.allure.cucumber8jvm.AllureCucumber8Jvm")
public class RunCucumberTest {}
