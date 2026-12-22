package com.compdfkit.generation.samples.executor;

import com.compdfkit.generation.samples.executor.GenerationSampleExecutor.SampleResult;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Holds the active in-memory CPDFDocument result across activities and provides
 * a single-threaded worker executor compliant with ComPDF Core threading rules.
 */
public final class GenerationSessionHolder {

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static SampleResult activeResult;

    private GenerationSessionHolder() {}

    public static ExecutorService worker() {
        return WORKER;
    }

    public static synchronized SampleResult getActiveResult() {
        return activeResult;
    }

    public static void replaceActiveResult(SampleResult nextResult) {
        final SampleResult previous;
        synchronized (GenerationSessionHolder.class) {
            previous = activeResult;
            activeResult = nextResult;
        }
        if (previous != null && previous != nextResult && previous.document != null) {
            WORKER.execute(() -> {
                try {
                    previous.document.close();
                } catch (Throwable ignored) {
                }
            });
        }
    }

    public static void clearIfMatches(SampleResult target) {
        final SampleResult toClose;
        synchronized (GenerationSessionHolder.class) {
            if (activeResult == target) {
                toClose = activeResult;
                activeResult = null;
            } else {
                toClose = null;
            }
        }
        if (toClose != null && toClose.document != null) {
            WORKER.execute(() -> {
                try {
                    toClose.document.close();
                } catch (Throwable ignored) {
                }
            });
        }
    }
}
