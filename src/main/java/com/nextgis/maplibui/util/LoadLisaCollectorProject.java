package com.nextgis.maplibui.util;

import android.accounts.AccountManager;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

import com.hypertrack.hyperlog.HyperLog;
import com.nextgis.maplib.datasource.ngw.CollectorResource;
import com.nextgis.maplib.datasource.ngw.Connection;
import com.nextgis.maplib.datasource.ngw.Connections;
import com.nextgis.maplib.map.CollectorProjectMetadata;
import com.nextgis.maplib.map.LayerGroup;
import com.nextgis.maplib.util.Constants;
import com.nextgis.maplib.util.LisaCatalog;
import com.nextgis.maplib.util.LisaCatalogLookup;
import com.nextgis.maplibui.R;
import com.nextgis.maplibui.activity.NGActivity;
import com.nextgis.maplibui.activity.NGWLoginActivity;
import com.nextgis.maplibui.dialog.SelectNGWResourceDialog;
import com.nextgis.maplibui.fragment.LayerFillProgressDialogFragment;
import com.nextgis.maplibui.service.LayerFillService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Loads projects visible to the selected Web GIS connection, independent of their folder.
 */
public final class LoadLisaCollectorProject {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    private LoadLisaCollectorProject() {
    }

    private static boolean live(Activity host) {
        return host != null && !host.isFinishing() && !host.isDestroyed();
    }

    /** A network reply can arrive after Android has already removed the dialog's decor. */
    static boolean finishProgress(Activity host, ProgressDialog progress) {
        if (host == null || host.isDestroyed() || progress == null || !progress.isShowing()
                || progress.getWindow() == null) return false;
        View decor = progress.getWindow().getDecorView();
        // A fast cached response may precede the first layout. WindowManager already owns
        // the parent in that interval even though isAttachedToWindow() is still false.
        if (decor.getParent() == null && !decor.isAttachedToWindow()) return false;
        try {
            progress.dismiss();
        } catch (IllegalArgumentException detached) {
            if (decor.getParent() != null && live(host)) throw detached;
            return false;
        }
        return live(host);
    }

    private static ProgressDialog startProgress(NGActivity activity) {
        if (!live(activity)) return null;
        ProgressDialog progress = ProgressDialog.show(activity,
                activity.getString(R.string.lisa_catalog_load_project),
                activity.getString(R.string.waiting), true, false);
        DefaultLifecycleObserver observer = new DefaultLifecycleObserver() {
            @Override public void onDestroy(LifecycleOwner owner) {
                owner.getLifecycle().removeObserver(this);
                finishProgress(activity, progress);
            }
        };
        progress.setOnDismissListener(dialog -> activity.getLifecycle().removeObserver(observer));
        activity.getLifecycle().addObserver(observer);
        return progress;
    }

    public static void start(NGActivity activity) {
        if (!live(activity)) {
            return;
        }
        AccountManager accountManager = AccountManager.get(activity);
        Connections connections = SelectNGWResourceDialog.fillConnections(activity, accountManager);
        if (connections.getChildrenCount() == 0) {
            com.nextgis.maplibui.util.FittedDialogs.compatBuilder(activity)
                    .setTitle(R.string.lisa_catalog_load_project)
                    .setMessage(R.string.lisa_catalog_need_account)
                    .setPositiveButton(R.string.ngw_account_add, (dialog, which) ->
                            activity.startActivity(new Intent(activity, NGWLoginActivity.class)))
                    .setNegativeButton(R.string.cancel, null)
                    .show();
            return;
        }
        if (connections.getChildrenCount() == 1) {
            loadFromConnection(activity, (Connection) connections.getChild(0));
            return;
        }
        String[] names = new String[connections.getChildrenCount()];
        Connection[] items = new Connection[connections.getChildrenCount()];
        for (int i = 0; i < connections.getChildrenCount(); i++) {
            Connection connection = (Connection) connections.getChild(i);
            items[i] = connection;
            names[i] = connection == null ? "" : connection.getName();
        }
        com.nextgis.maplibui.util.FittedDialogs.compatBuilder(activity)
                .setTitle(R.string.ngw_accounts)
                .setItems(names, (dialog, which) -> {
                    if (which >= 0 && which < items.length && items[which] != null) {
                        loadFromConnection(activity, items[which]);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private static void loadFromConnection(NGActivity activity, Connection connection) {
        ProgressDialog progress = startProgress(activity);
        if (progress == null) return;
        EXECUTOR.execute(() -> {
            boolean connected = connection != null && connection.connect(false);
            List<LisaCatalog.Ref> projects = connected
                    ? LisaCatalogLookup.listAccessibleProjects(connection) : null;
            activity.runOnUiThread(() -> {
                if (!finishProgress(activity, progress)) {
                    return;
                }
                if (!connected) {
                    Toast.makeText(activity, R.string.lisa_catalog_connect_failed, Toast.LENGTH_LONG)
                            .show();
                    return;
                }
                if (projects == null) {
                    Toast.makeText(activity, R.string.lisa_catalog_not_found, Toast.LENGTH_LONG)
                            .show();
                    return;
                }
                if (projects.isEmpty()) {
                    Toast.makeText(activity, R.string.lisa_catalog_no_projects, Toast.LENGTH_LONG)
                            .show();
                    return;
                }
                showProjectList(activity, connection, projects);
            });
        });
    }

    private static void showProjectList(
            NGActivity activity,
            Connection connection,
            List<LisaCatalog.Ref> projects) {
        if (!live(activity)) return;
        float density = activity.getResources().getDisplayMetrics().density;
        String[] names = LisaCatalog.displayNames(projects);
        final int[] selected = {-1};
        // Keep long, multi-page catalogues scrollable without constructing every row on Main.
        android.widget.BaseAdapter rows = new android.widget.BaseAdapter() {
            @Override public int getCount() { return names.length; }
            @Override public LisaCatalog.Ref getItem(int index) { return projects.get(index); }
            @Override public long getItemId(int index) { return getItem(index).remoteId; }
            @Override public boolean hasStableIds() { return true; }
            @Override public View getView(int index, View recycled, android.view.ViewGroup parent) {
                CheckedTextView row = recycled instanceof CheckedTextView
                        ? (CheckedTextView) recycled : new CheckedTextView(activity);
                row.setText(names[index]);
                row.setTextSize(18f);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setMinHeight(dp(density,60));
                row.setPadding(dp(density,18),dp(density,10),dp(density,18),dp(density,10));
                row.setCheckMarkDrawable(android.R.drawable.btn_radio);
                row.setChecked(index == selected[0]);
                return row;
            }
        };
        AlertDialog dialog = FittedDialogs.compatBuilder(activity)
                .setTitle(R.string.lisa_catalog_load_project)
                .setSingleChoiceItems(rows, -1, (window, index) -> {
                    if (!live(activity) || index < 0 || index >= projects.size()) return;
                    selected[0] = index;
                    Button load = ((AlertDialog) window).getButton(AlertDialog.BUTTON_POSITIVE);
                    if (load != null) load.setEnabled(true);
                })
                .setPositiveButton(R.string.lisa_catalog_load, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(shown -> {
            Button load = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (load == null) {
                return;
            }
            load.setEnabled(false);
            load.setOnClickListener(v -> {
                if (selected[0] < 0 || selected[0] >= projects.size()) {
                    return;
                }
                dialog.dismiss();
                importProject(activity, connection, projects.get(selected[0]));
            });
        });
        dialog.show();
    }

    private static int dp(float density, int value) {
        return Math.round(value * density);
    }

    private static void importProject(
            NGActivity activity,
            Connection connection,
            LisaCatalog.Ref project) {
        ProgressDialog progress = startProgress(activity);
        if (progress == null) return;
        EXECUTOR.execute(() -> {
            CollectorResource collector = LisaCatalogLookup.loadCollector(
                    connection, project.remoteId);
            activity.runOnUiThread(() -> {
                if (!finishProgress(activity, progress)) {
                    return;
                }
                if (collector == null) {
                    Toast.makeText(activity, R.string.error, Toast.LENGTH_LONG).show();
                    return;
                }
                startImport(activity, collector);
            });
        });
    }

    private static void startImport(Activity activity, CollectorResource collector) {
        if (!live(activity)) return;
        if (ProjectSyncInterruption.confirmAndRun(
                activity, () -> startImport(activity, collector))) {
            return;
        }
        if (collector == null || collector.getConnection() == null) {
            Toast.makeText(activity, R.string.error, Toast.LENGTH_LONG).show();
            return;
        }
        if (!collector.isSnapshotComplete()) {
            HyperLog.e(Constants.TAG, "Lisa catalog import: incomplete snapshot remoteId="
                    + collector.getRemoteId() + " error=" + collector.getSnapshotError());
            Toast.makeText(activity, R.string.ngw_collector_incomplete_snapshot, Toast.LENGTH_LONG)
                    .show();
            return;
        }
        if (collector.getProjectItems().isEmpty()) {
            Toast.makeText(activity, R.string.ngw_collector_no_supported_layers, Toast.LENGTH_LONG)
                    .show();
            return;
        }
        Connection connection = collector.getConnection();
        CollectorProjectMetadata metadata = CollectorProjectMetadata.create(
                connection.getName(),
                collector.getRemoteId(),
                collector.getName(),
                collector.getProjectDistrict());
        CollectorProjectRegistry.PrepareWorkspaceResult prepareResult =
                CollectorProjectRegistry.prepareCollectorProjectWorkspaceForImport(
                        activity, metadata);
        LayerGroup workspace = prepareResult.getWorkspace();
        if (workspace == null) {
            if (prepareResult.isBusy()) {
                com.nextgis.maplibui.util.FittedDialogs.compatBuilder(activity)
                        .setTitle(R.string.ngw_collector_import_busy_title)
                        .setMessage(R.string.ngw_collector_import_busy_message)
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
                return;
            }
            Toast.makeText(activity, R.string.error, Toast.LENGTH_LONG).show();
            return;
        }
        ProjectOperationCoordinator.Lease importLease = prepareResult.getOperationLease();
        if (importLease == null) {
            Toast.makeText(activity, R.string.error, Toast.LENGTH_LONG).show();
            return;
        }
        boolean leaseTransferred = false;
        try {
        ArrayList<Intent> batch = new ArrayList<>();
        CollectorProjectImportHelper.Result result =
                CollectorProjectImportHelper.appendImportTasks(
                        activity, workspace, collector, batch);
        if (result == CollectorProjectImportHelper.Result.NO_SUPPORTED_ITEMS) {
            Toast.makeText(activity, R.string.ngw_collector_no_supported_layers, Toast.LENGTH_LONG)
                    .show();
            return;
        }
        if (result == CollectorProjectImportHelper.Result.FAILED) {
            Toast.makeText(activity, R.string.error, Toast.LENGTH_LONG).show();
            return;
        }
        if (!batch.isEmpty()) {
            if (!LayerFillService.startFillBatch(activity, batch, importLease)) {
                Toast.makeText(activity, R.string.error, Toast.LENGTH_LONG).show();
                return;
            }
            leaseTransferred = true;
            LayerFillProgressDialogFragment.startBatchFillProgress(activity);
        }
        workspace.save();
        } finally {
            if (!leaseTransferred) {
                importLease.close();
            }
        }
    }
}
