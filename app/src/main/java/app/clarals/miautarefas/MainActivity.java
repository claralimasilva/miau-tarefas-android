package app.clarals.miautarefas;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.browser.customtabs.CustomTabsIntent;

/** Browser launcher only. No page embedding, auth interception, or local account state. */
public final class MainActivity extends Activity {
    private static final Uri PANEL = Uri.parse("https://miau-tarefas.vercel.app/");
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        createScreen();
        // Never automatically reopen when the user returns, rotates the screen,
        // or Android recreates an existing activity after a process death.
        if (state == null) {
            openPanel();
        }
    }

    private void createScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout column = new LinearLayout(this);
        int padding = dp(24);
        column.setPadding(padding, padding, padding, padding);
        column.setGravity(Gravity.CENTER);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setBackgroundColor(getColor(R.color.miau_background));
        scroll.addView(column);

        ImageView icon = new ImageView(this);
        icon.setImageResource(R.drawable.miau_icon);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        column.addView(icon, new LinearLayout.LayoutParams(dp(80), dp(80)));

        TextView title = new TextView(this);
        title.setText(R.string.app_name);
        title.setTextColor(getColor(R.color.miau_text));
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        if (Build.VERSION.SDK_INT >= 28) {
            title.setAccessibilityHeading(true);
        }
        addWithGap(column, title, 12);

        TextView hint = new TextView(this);
        hint.setText(R.string.browser_hint);
        hint.setTextColor(getColor(R.color.miau_text));
        hint.setTextSize(16);
        hint.setGravity(Gravity.CENTER);
        addWithGap(column, hint, 12);

        Button reopen = new Button(this);
        reopen.setText(R.string.open_panel);
        reopen.setMinHeight(dp(48));
        reopen.setOnClickListener(view -> openPanel());
        addWithGap(column, reopen, 20);

        Button browser = new Button(this);
        browser.setText(R.string.open_browser);
        browser.setMinHeight(dp(48));
        browser.setOnClickListener(view -> openBrowser());
        addWithGap(column, browser, 8);

        status = new TextView(this);
        status.setTextColor(getColor(R.color.miau_text));
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        status.setVisibility(View.GONE);
        addWithGap(column, status, 12);

        TextView credit = new TextView(this);
        credit.setText(R.string.developer_credit);
        credit.setTextColor(getColor(R.color.miau_text));
        credit.setTextSize(12);
        credit.setGravity(Gravity.CENTER);
        addWithGap(column, credit, 20);
        setContentView(scroll);
    }

    private void addWithGap(LinearLayout parent, View child, int gap) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(gap);
        parent.addView(child, params);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void openPanel() {
        status.setVisibility(View.GONE);
        try {
            new CustomTabsIntent.Builder()
                .setColorScheme(CustomTabsIntent.COLOR_SCHEME_SYSTEM)
                .setShowTitle(true)
                .build()
                .launchUrl(this, PANEL);
        } catch (ActivityNotFoundException | SecurityException error) {
            openBrowser();
        }
    }

    private void openBrowser() {
        status.setVisibility(View.GONE);
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, PANEL);
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException error) {
            status.setText(R.string.browser_missing);
            status.setVisibility(View.VISIBLE);
        }
    }
}
