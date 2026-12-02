package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.ExtensionResponse.Error.ExceptionType;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.catalog.entities.Issue;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.catalog.extresp.ExtensionResponseFactory;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.catalog.extresp.TelemetryHelper;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.impl.transformers.IssueTransformer;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.impl.validation.IssueKeyValidator;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.integration.JiraApiClient;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Issues area — the one business catalog request this extension exposes: Get Issue by Key.
 */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "50d95e1e-1d1a-402e-8354-f6ee5b292977")
public class IssuesArea {

    private static final Logger LOG = LoggerFactory.getLogger(IssuesArea.class);
    private static final String TELEMETRY_PREFIX = "samplejiraextension2";

    private final JiraApiClient client;
    private final TelemetryHelper telemetry;
    private final String invokerId;

    @Inject
    public IssuesArea(JiraApiClient client, TelemetryHelper telemetry, Invoker invoker) {
        this.client = client;
        this.telemetry = telemetry;
        this.invokerId = invoker.getInvokerId();
    }

    @CatalogRequest(
            id = "localDomainRequest_9e1c4a7b-6d82-4f3e-a1b5-c2d3e4f5a6b7",
            name = "Get Issue by Key",
            description = "Look up a single Jira issue by its key or numeric id.",
            area = "Issues",
            type = CatalogRequest.Type.QUERY_SYSTEM)
    @Field.Desc(name = "Issue", type = "Entity(Issue)", required = false)
    public ExtensionResponse getIssueByKey(
            @Field.Text(name = "Issue Key/Id", required = true,
                    description = "The Jira issue key (e.g. PROJ-123) or numeric id (e.g. 10001).",
                    attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {}) String issueIdOrKey,
            @Field.Text(name = "Fields", required = false,
                    description = "Optional comma-separated list of fields to return (Jira's 'fields' query parameter). Leave blank for Jira's default field set.",
                    attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {}) String fields,
            @Field.Text(name = "Expand", required = false,
                    description = "Optional comma-separated list of extra data to expand (Jira's 'expand' query parameter), e.g. renderedFields.",
                    attributes = {@Attribute(name = "visualWidth", value = "M")}, options = {}) String expand) {
        return audited("GetIssueByKey", () -> {
            String validatedKey = IssueKeyValidator.validate(issueIdOrKey);
            JsonObject json = client.getIssue(validatedKey, fields, expand);
            Issue issue = IssueTransformer.transform(json);
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("Issue", issue);
            return ExtensionResponseFactory.ok(out);
        });
    }

    // ---- the uniform audited wrapper: try/catch -> classify -> ExtensionResponse + telemetry ----
    @FunctionalInterface
    private interface CheckedSupplier<T> {
        T get() throws Exception;
    }

    private ExtensionResponse audited(String name, CheckedSupplier<ExtensionResponse> action) {
        String prefix = TELEMETRY_PREFIX + "." + name;
        long t0 = telemetry.start(prefix);
        LOG.info("Catalog '{}' started for invoker {}", name, invokerId);
        try {
            ExtensionResponse response = action.get();
            LOG.info("Catalog '{}' ok in {}ms for invoker {}", name, System.currentTimeMillis() - t0, invokerId);
            telemetry.recordSuccess(prefix, t0);
            return response;
        } catch (SecurityException e) {
            LOG.error("Catalog '{}' AUTH failure for invoker {}: {}", name, invokerId, e.getMessage());
            telemetry.recordError(prefix, t0, e);
            return ExtensionResponseFactory.failure(e.getMessage(), ExceptionType.AUTHENTICATION_ERROR);
        } catch (IllegalArgumentException e) {
            LOG.warn("Catalog '{}' INPUT failure for invoker {}: {}", name, invokerId, e.getMessage());
            telemetry.recordError(prefix, t0, e);
            return ExtensionResponseFactory.failure(e.getMessage(), ExceptionType.INPUT_ERROR);
        } catch (Exception e) {
            LOG.error("Catalog '{}' SYSTEM failure for invoker {}: {}", name, invokerId, e.getMessage(), e);
            telemetry.recordError(prefix, t0, e);
            return ExtensionResponseFactory.failure(e.getMessage(), ExceptionType.SYSTEM_ERROR);
        }
    }
}
