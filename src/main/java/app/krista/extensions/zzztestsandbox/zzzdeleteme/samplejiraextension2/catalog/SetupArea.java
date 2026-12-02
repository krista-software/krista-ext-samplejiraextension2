package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.ExtensionResponseBuilder;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.integration.JiraApiClient;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Setup area — the standard Test Connection + Health Check requests. Area name is exactly "Setup"
 * (capital S, lowercase u), matching the platform's standard connectivity-area convention.
 */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "50d95e1e-1d1a-402e-8354-f6ee5b292977")
public class SetupArea {

    private static final Logger LOG = LoggerFactory.getLogger(SetupArea.class);

    private final JiraApiClient client;
    private final String invokerId;

    @Inject
    public SetupArea(JiraApiClient client, Invoker invoker) {
        this.client = client;
        this.invokerId = invoker.getInvokerId();
    }

    @CatalogRequest(
            id = "localDomainRequest_7f3a9c2e-4b61-4e2a-9d5b-1a2c3e4f5a6b",
            name = "Test Connection",
            description = "Validate connectivity and authentication against Jira Cloud.",
            area = "SetUp",
            type = CatalogRequest.Type.QUERY_SYSTEM)
    @Field.Boolean(name = "Success", required = false)
    @Field.Text(name = "Message", required = false)
    public ExtensionResponse testConnection() {
        Map<String, Object> out = new LinkedHashMap<>();
        try {
            JsonObject myself = client.getMyself();
            String displayName = myself.has("displayName") && !myself.get("displayName").isJsonNull()
                    ? myself.get("displayName").getAsString() : "the configured account";
            out.put("Success", true);
            out.put("Message", "Connected to Jira as " + displayName + ".");
            LOG.info("Test connection succeeded for invoker {}", invokerId);
        } catch (Exception e) {
            LOG.error("Test connection failed for invoker {}", invokerId, e);
            out.put("Success", false);
            out.put("Message", e.getMessage());
        }
        return new ExtensionResponseBuilder().success(out).build();
    }

    @CatalogRequest(
            id = "localDomainRequest_2b6d8e1f-5a73-4c9d-8e2f-3b4c5d6e7f80",
            name = "Health Check",
            description = "Check extension JVM health and Jira connectivity.",
            area = "SetUp",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field.Boolean(name = "Is Healthy", required = false)
    @Field(name = "Heap Used MB", type = "Number", required = false)
    @Field.Text(name = "Details", required = false)
    public ExtensionResponse healthCheck() {
        Map<String, Object> out = new LinkedHashMap<>();
        MemoryMXBean memBean = ManagementFactory.getMemoryMXBean();
        long heapUsedMb = memBean.getHeapMemoryUsage().getUsed() / (1024 * 1024);
        boolean healthy;
        String details;
        try {
            client.getMyself();
            healthy = true;
            details = "OK — JVM running, Jira reachable and authenticated.";
        } catch (Exception e) {
            LOG.error("Health check connectivity probe failed for invoker {}", invokerId, e);
            healthy = false;
            details = "JVM running, but Jira connectivity failed: " + e.getMessage();
        }
        out.put("Is Healthy", healthy);
        out.put("Heap Used MB", (double) heapUsedMb);
        out.put("Details", details);
        return new ExtensionResponseBuilder().success(out).build();
    }
}
