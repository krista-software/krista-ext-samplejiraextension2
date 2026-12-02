package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2;

import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Extension;
import app.krista.extension.impl.anno.Field;
import app.krista.extension.impl.anno.InvokerRequest;
import app.krista.extension.impl.anno.Java;
import app.krista.extension.impl.anno.StaticResource;
import app.krista.extension.impl.anno.ChangeLog;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.integration.JiraApiClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.io.IOException;
import java.util.Map;

/**
 * SampleJiraextension2 extension entry point.
 *
 * Authentication is Krista pattern A (Jira Cloud API-token / Basic auth): a Jira site URL, an account
 * email, and a secured API token are collected as plain Setup-tab connection fields — there is no
 * login/redirect flow, so no custom Authentication tab, RequestAuthenticator, or JAX-RS application is
 * needed (see krista-extension-scaffolding/references/authentication-patterns.md, Pattern A).
 */
@Field.Text(value = SampleJiraextension2Attributes.HOST_URL, required = true,
        description = "Your Jira Cloud site address, e.g. https://your-domain.atlassian.net")
@Field.Text(value = SampleJiraextension2Attributes.EMAIL, required = true,
        description = "The email address of the Atlassian account the API token belongs to")
@Field.Text(value = SampleJiraextension2Attributes.API_TOKEN, isSecured = true, required = true,
        description = "A Jira API token generated at id.atlassian.com/manage-profile/security/api-tokens")
@Extension(name = "SampleJiraextension2", version = "1.0.0",
        description = "Krista integration with Jira Cloud: look up a single issue by its key.")
@StaticResource(path = "docs", file = "docs")
@ChangeLog(file = "docs/pages/ReleaseNotes.md")
@Java(version = Java.Version.JAVA_21)
public final class SampleJiraextension2Extension {

    private static final Logger LOGGER = LoggerFactory.getLogger(SampleJiraextension2Extension.class);

    private final Invoker invoker;
    private final SampleJiraextension2Attributes attributes;

    @Inject
    public SampleJiraextension2Extension(Invoker invoker, SampleJiraextension2Attributes attributes) {
        this.invoker = invoker;
        this.attributes = attributes;
    }

    /** Setup-tab tabs. Pattern A needs only the bundled Documentation site — no custom Auth/Audit tab. */
    @InvokerRequest(InvokerRequest.Type.CUSTOM_TABS)
    public Map<String, String> customTabs() {
        return Map.of("Documentation", "static/docs");
    }

    /** Validate configuration before it is saved. Throws to reject an incomplete/malformed save. */
    @InvokerRequest(InvokerRequest.Type.VALIDATE_ATTRIBUTES)
    public void validateAttributes(Map<String, Object> connectionAttributes) {
        SampleJiraextension2Attributes candidate = SampleJiraextension2Attributes.create(invoker, connectionAttributes);
        candidate.validate();
    }

    /** Setup-tab Test Connection button: verify the saved credentials actually work against Jira. */
    @InvokerRequest(InvokerRequest.Type.TEST_CONNECTION)
    public void testConnection() throws IOException {
        attributes.validate();
        new JiraApiClient(attributes).getMyself();
        LOGGER.info("Test connection succeeded for invoker {}", invoker.getInvokerId());
    }

    /** React to Setup-tab configuration changes. */
    @InvokerRequest(InvokerRequest.Type.INVOKER_UPDATED)
    public void attributesUpdated(Map<String, Object> oldAttributes, Map<String, Object> newAttributes) {
        attributes.update(newAttributes);
    }
}
