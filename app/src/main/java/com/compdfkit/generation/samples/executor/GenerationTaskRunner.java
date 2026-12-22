package com.compdfkit.generation.samples.executor;

import android.app.Activity;

import com.compdfkit.core.document.CPDFSdk;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor.SampleRequest;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor.SampleResult;

/**
 * Coordinates SDK license initialization and background PDF generation on the shared worker queue.
 */
public final class GenerationTaskRunner {

    public interface Callback {
        void onInitializingSdk();
        void onGenerating();
        void onSuccess(SampleResult result);
        void onError(String title, String message);
    }

    private GenerationTaskRunner() {}

    public static void run(Activity activity, SampleRequest request, Callback callback) {
        if (CPDFSdk.isInitialized()) {
            callback.onGenerating();
            executeOnWorker(activity, request, callback);
            return;
        }

        callback.onInitializingSdk();
        CPDFSdk.initWithPath(activity.getApplicationContext(), GenerationSampleExecutor.LICENSE_ASSET_PATH,
                (verifyCode, verifyMsg) -> activity.runOnUiThread(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    if (verifyCode != CPDFSdk.VERIFY_SUCCESS) {
                        callback.onError("SDK Initialization Failed",
                                "Error code: " + verifyCode + "\n" + verifyMsg);
                        return;
                    }
                    callback.onGenerating();
                    executeOnWorker(activity, request, callback);
                }));
    }

    private static void executeOnWorker(Activity activity, SampleRequest request, Callback callback) {
        GenerationSessionHolder.worker().execute(() -> {
            try {
                SampleResult result = GenerationSampleExecutor.execute(activity.getApplicationContext(), request);
                GenerationSessionHolder.replaceActiveResult(result);
                activity.runOnUiThread(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    callback.onSuccess(result);
                });
            } catch (Throwable error) {
                activity.runOnUiThread(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    callback.onError("Generation Failed",
                            GenerationSampleExecutor.formatErrorMessage(error));
                });
            }
        });
    }
}
