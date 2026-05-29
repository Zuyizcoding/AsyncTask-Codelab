package com.example.asynctask;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.lang.ref.WeakReference;

/**
 * MainActivity for the AsyncTask codelab.
 *
 * Google Developer Training – Unit 3, Lesson 7.1
 * https://google-developer-training.github.io/android-developer-fundamentals-coursepracticals/
 *        en/Unit%203/71_p_create_an_asynctask.html
 *
 * Purpose of this lab: demonstrate AsyncTask's four lifecycle methods and how
 * background work is separated from UI-thread work.
 *
 * NOTE: AsyncTask was deprecated in API level 30. It is used here exclusively for
 * educational purposes, in line with the official Google Developer Training codelab.
 * In production code, prefer WorkManager, Executors + Handler, or Kotlin coroutines.
 */
public class MainActivity extends AppCompatActivity {

    private Button     buttonStart;
    private ProgressBar progressBar;
    private TextView   textViewResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Bind views
        buttonStart    = findViewById(R.id.button_start);
        progressBar    = findViewById(R.id.progressbar);
        textViewResult = findViewById(R.id.textview_result);

        // When the user taps "Start Task", create a fresh SimpleAsyncTask and execute it.
        buttonStart.setOnClickListener(v -> {
            // Disable the button to prevent multiple simultaneous tasks
            buttonStart.setEnabled(false);
            new SimpleAsyncTask(this).execute();
        });
    }

    // -------------------------------------------------------------------------
    //  Inner AsyncTask subclass
    // -------------------------------------------------------------------------

    /**
     * SimpleAsyncTask simulates a long-running background operation.
     *
     * Type parameters:
     *   Params   = Void   (no input parameters needed)
     *   Progress = String (intermediate progress messages published to the UI)
     *   Result   = String (the final result delivered to onPostExecute)
     *
     * @SuppressWarnings("deprecation") – AsyncTask is deprecated as of API 30.
     * This suppression is intentional: the class is used here strictly for the
     * Google Developer Training Unit 3, Lesson 7.1 codelab exercise, which
     * teaches the AsyncTask API before introducing modern alternatives.
     */
    @SuppressWarnings("deprecation")
    private static class SimpleAsyncTask extends AsyncTask<Void, String, String> {

        /**
         * WeakReference prevents a memory leak:
         * if the Activity is destroyed while the task is running the GC can
         * still collect it because we only hold a weak (non-owning) reference.
         */
        private final WeakReference<MainActivity> activityRef;

        SimpleAsyncTask(MainActivity activity) {
            this.activityRef = new WeakReference<>(activity);
        }

        // -----------------------------------------------------------------
        // 1. onPreExecute() – runs on the MAIN (UI) THREAD
        //    Called immediately before doInBackground().
        //    Safe to update the UI here.
        // -----------------------------------------------------------------
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            MainActivity activity = activityRef.get();
            if (activity == null) return;

            // Show the ProgressBar so the user knows work has started
            activity.progressBar.setVisibility(View.VISIBLE);
            activity.textViewResult.setText("Starting task…");
        }

        // -----------------------------------------------------------------
        // 2. doInBackground() – runs on a BACKGROUND (worker) THREAD
        //    Must NOT touch any UI views directly.
        //    Use publishProgress() to send updates to onProgressUpdate().
        //    Return the final result; it is handed to onPostExecute().
        // -----------------------------------------------------------------
        @Override
        protected String doInBackground(Void... voids) {

            // Publish an intermediate status update to the UI thread
            publishProgress("Working in background… (step 1/2)");

            try {
                // Simulate a slow operation (e.g., network call, file I/O)
                Thread.sleep(1000); // sleep 1 second
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // Publish a second progress update
            publishProgress("Almost done… (step 2/2)");

            try {
                Thread.sleep(1000); // sleep another second (total ≈ 2 s)
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // Return the result string that will be passed to onPostExecute()
            return "Task complete! ✓";
        }

        // -----------------------------------------------------------------
        // 3. onProgressUpdate() – runs on the MAIN (UI) THREAD
        //    Called each time publishProgress() is invoked in doInBackground().
        //    Safe to update the UI here.
        // -----------------------------------------------------------------
        @Override
        protected void onProgressUpdate(String... values) {
            super.onProgressUpdate(values);
            MainActivity activity = activityRef.get();
            if (activity == null) return;

            // Display the latest progress message in the TextView
            activity.textViewResult.setText(values[0]);
        }

        // -----------------------------------------------------------------
        // 4. onPostExecute() – runs on the MAIN (UI) THREAD
        //    Called when doInBackground() returns.
        //    The parameter is the value returned by doInBackground().
        //    Safe to update the UI here.
        // -----------------------------------------------------------------
        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            MainActivity activity = activityRef.get();
            if (activity == null) return;

            // Hide the ProgressBar – the task has finished
            activity.progressBar.setVisibility(View.GONE);

            // Show the final result in the TextView
            activity.textViewResult.setText(result);

            // Re-enable the button so the user can run the task again
            activity.buttonStart.setEnabled(true);
        }
    }
}
