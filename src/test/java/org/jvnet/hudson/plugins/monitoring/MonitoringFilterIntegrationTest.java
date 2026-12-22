package org.jvnet.hudson.plugins.monitoring;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;

import org.htmlunit.html.HtmlPage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class MonitoringFilterIntegrationTest {

    private JenkinsRule rule;

    // before Jenkins starts, otherwise nodes are already monitored when the test begins
    @BeforeAll
    static void beforeAll() {
        System.setProperty("javamelody.nodes-monitoring-disabled", "true");
    }

    @AfterAll
    static void afterAll() {
        System.clearProperty("javamelody.nodes-monitoring-disabled");
    }

    @BeforeEach
    void beforeEach(JenkinsRule rule) {
        this.rule = rule;
    }

	@Test
	void test() throws Exception {
        try (JenkinsRule.WebClient wc = rule.createWebClient()) {
            HtmlPage page = wc.goTo("monitoring");
            assertThat(page.getTitleText(), startsWith("Monitoring JavaMelody"));
        }
    }

    // the list of processes can be empty on some systems, so only the PDF link of the report is checked
    @ParameterizedTest
    @CsvSource({ "processes, PDF", "heaphisto, java.lang.String", "mbeans, java.lang" })
    void testNodePartWhenNothingWasCollected(String part, String expected) throws Exception {
        String nodeName = rule.createOnlineSlave().getNodeName();
        try (JenkinsRule.WebClient wc = rule.createWebClient()) {
            HtmlPage page = wc.goTo("monitoring/nodes/" + nodeName + "?part=" + part);
            assertThat(page.asNormalizedText(), containsString(expected));
        }
    }
}
