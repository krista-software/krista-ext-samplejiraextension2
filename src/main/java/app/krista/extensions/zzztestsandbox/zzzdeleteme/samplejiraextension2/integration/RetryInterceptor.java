package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension2.integration;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/** Retries only transient failures (429/502/503/504 + IOException) with exponential backoff + jitter. */
final class RetryInterceptor implements Interceptor {

    private static final Logger LOG = LoggerFactory.getLogger(RetryInterceptor.class);
    private static final int MAX_ATTEMPTS = 3;
    private static final long BASE_DELAY_MILLIS = 500L;

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        Response response = null;
        IOException lastException = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                if (response != null) {
                    response.close();
                }
                response = chain.proceed(request);
                if (shouldRetry(response.code()) && attempt < MAX_ATTEMPTS) {
                    LOG.warn("Jira API HTTP {} — retry {}/{}", response.code(), attempt, MAX_ATTEMPTS);
                    sleep(delayFor(attempt));
                    continue;
                }
                return response;
            } catch (IOException e) {
                lastException = e;
                if (attempt < MAX_ATTEMPTS) {
                    sleep(delayFor(attempt));
                } else {
                    throw e;
                }
            }
        }
        if (lastException != null) {
            throw lastException;
        }
        return response;
    }

    private static boolean shouldRetry(int code) {
        return code == 429 || code == 502 || code == 503 || code == 504;
    }

    private static long delayFor(int attempt) {
        if (attempt == 1) {
            return 0;
        }
        long base = (long) Math.pow(2, attempt - 2) * BASE_DELAY_MILLIS;
        return base + (long) (Math.random() * base * 0.5);
    }

    private static void sleep(long millis) {
        try {
            TimeUnit.MILLISECONDS.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
