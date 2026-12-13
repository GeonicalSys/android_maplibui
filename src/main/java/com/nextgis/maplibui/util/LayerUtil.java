/*
 * Project:  NextGIS Mobile
 * Purpose:  Mobile GIS for Android.
 * Author:   Dmitry Baryshnikov (aka Bishop), bishop.dev@gmail.com
 * Author:   Stanislav Petriakov, becomeglory@gmail.com
 * *****************************************************************************
 * Copyright (c) 2015-2021 NextGIS, info@nextgis.com
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.nextgis.maplibui.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Toast;

import com.hypertrack.hyperlog.HyperLog;
import com.nextgis.maplib.api.IGISApplication;
import com.nextgis.maplib.api.ILayer;
import com.nextgis.maplib.datasource.GeoGeometry;
import com.nextgis.maplib.map.VectorLayer;
import com.nextgis.maplib.util.Constants;
import com.nextgis.maplib.util.FileUtil;
import com.nextgis.maplib.util.GeoConstants;
import com.nextgis.maplibui.R;
import com.nextgis.maplibui.activity.FormBuilderModifyAttributesActivity;
import com.nextgis.maplibui.activity.ModifyAttributesActivity;
import com.nextgis.maplibui.activity.NGActivity;
import com.nextgis.maplibui.api.IVectorLayerUI;
import com.nextgis.maplibui.service.LayerFillService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

import static com.nextgis.maplibui.util.ConstantsUI.KEY_FEATURE_ID;
import static com.nextgis.maplibui.util.ConstantsUI.KEY_FORM_PATH;
import static com.nextgis.maplibui.util.ConstantsUI.KEY_GEOMETRY;
import static com.nextgis.maplibui.util.ConstantsUI.KEY_GEOMETRY_CHANGED;
import static com.nextgis.maplibui.util.ConstantsUI.KEY_LAYER_ID;
import static com.nextgis.maplibui.util.ConstantsUI.KEY_META_PATH;

/**
 * Raster and vector layer utilities
 */
public final class LayerUtil {
    public static ArrayList<String> fillLookupTableIds(File path) throws IOException, JSONException {
        String formText = FileUtil.readFromFile(path);
        JSONArray formJson = new JSONArray(formText);
        ArrayList<String> lookupTableIds = new ArrayList<>();

        for (int i = 0; i < formJson.length(); i++) {
            JSONObject element = formJson.getJSONObject(i);
            if (ConstantsUI.JSON_COMBOBOX_VALUE.equals(element.optString(Constants.JSON_TYPE_KEY))) {
                element = element.getJSONObject(ConstantsUI.JSON_ATTRIBUTES_KEY);
                if (element.has(ConstantsUI.JSON_NGW_ID_KEY))
                    if (element.getLong(ConstantsUI.JSON_NGW_ID_KEY) != -1)
                        lookupTableIds.add(element.getLong(ConstantsUI.JSON_NGW_ID_KEY) + "");
            }
        }

        return lookupTableIds;
    }
    /** Collect only the lookup bindings consumed by supported NGFP layouts. */
    public static ArrayList<String> fillLookupTableIdsForPrefetch(File path) throws IOException, JSONException {
        Object form = new org.json.JSONTokener(FileUtil.readFromFile(path)).nextValue();
        java.util.LinkedHashSet<String> ids = new java.util.LinkedHashSet<>();
        if (form instanceof JSONArray) {
            collectLookupElements((JSONArray) form, ids);
        } else if (form instanceof JSONObject) {
            JSONArray tabs = ((JSONObject) form).getJSONArray(ConstantsUI.JSON_TABS_KEY);
            for (int i = 0; i < tabs.length(); i++) {
                JSONObject tab = tabs.getJSONObject(i);
                if (!tab.isNull(ConstantsUI.JSON_ALBUM_ELEMENTS_KEY))
                    collectLookupElements(tab.getJSONArray(ConstantsUI.JSON_ALBUM_ELEMENTS_KEY), ids);
                if (!tab.isNull(ConstantsUI.JSON_PORTRAIT_ELEMENTS_KEY))
                    collectLookupElements(tab.getJSONArray(ConstantsUI.JSON_PORTRAIT_ELEMENTS_KEY), ids);
            }
        } else {
            throw new JSONException("Expected NGFP array or tabs layout");
        }
        return new ArrayList<>(ids);
    }

    private static void collectLookupElements(JSONArray elements, java.util.LinkedHashSet<String> ids)
            throws JSONException {
        for (int i = 0; i < elements.length(); i++) {
            JSONObject element = elements.getJSONObject(i);
            String type = element.optString(Constants.JSON_TYPE_KEY);
            if (ConstantsUI.JSON_COMBOBOX_VALUE.equals(type)) {
                JSONObject attributes = element.getJSONObject(ConstantsUI.JSON_ATTRIBUTES_KEY);
                if (attributes.has(ConstantsUI.JSON_NGW_ID_KEY)) {
                    long id = attributes.getLong(ConstantsUI.JSON_NGW_ID_KEY);
                    if (id != -1) ids.add(Long.toString(id));
                }
            } else if (ConstantsUI.JSON_TABS_KEY.equals(type)) {
                JSONArray pages = element.getJSONArray(ConstantsUI.JSON_PAGES_KEY);
                for (int j = 0; j < pages.length(); j++)
                    collectLookupElements(pages.getJSONObject(j).getJSONArray(ConstantsUI.JSON_ELEMENTS_KEY), ids);
            }
        }
    }


    public static void showEditForm(VectorLayer layer, Context context, long featureId, GeoGeometry geometry,
                                    long mFormId) {
        showEditForm(layer, context, featureId, geometry, mFormId, false, null);
    }

    public static void showEditForm(VectorLayer layer, Context context, long featureId, GeoGeometry geometry,
                                    long mFormId, boolean applyFormDraft) {
        showEditForm(layer, context, featureId, geometry, mFormId, applyFormDraft, null);
    }

    private static void showEditForm(
            VectorLayer layer,
            Context context,
            long featureId,
            GeoGeometry geometry,
            long mFormId,
            boolean applyFormDraft,
            Boolean geometryChangedOverride) {
        showEditForm(layer, context, featureId, geometry, mFormId, applyFormDraft, geometryChangedOverride, null);
    }

    public static boolean showSessionEditForm(VectorLayer layer, Context context, long featureId,
                                               GeoGeometry geometry, String walkSessionId) {
        return showEditForm(layer, context, featureId, geometry, -1, false, null, walkSessionId);
    }

    public static boolean showSessionEditForm(VectorLayer layer, Context context, long featureId,
            GeoGeometry geometry, String walkSessionId, Bundle initialValues) {
        return showEditForm(layer, context, featureId, geometry, -1, false, null, walkSessionId, initialValues);
    }

    private static boolean showEditForm(VectorLayer layer, Context context, long featureId,
                                        GeoGeometry geometry, long mFormId, boolean applyFormDraft,
                                        Boolean geometryChangedOverride, String walkSessionId) {
        return showEditForm(layer, context, featureId, geometry, mFormId, applyFormDraft,
                geometryChangedOverride, walkSessionId, null);
    }

    private static boolean showEditForm(VectorLayer layer, Context context, long featureId,
            GeoGeometry geometry, long mFormId, boolean applyFormDraft,
            Boolean geometryChangedOverride, String walkSessionId, Bundle initialValues) {
        if (!layer.isFieldsInitialized()) {
            Toast.makeText(context, context.getString(R.string.error_layer_not_inited), Toast.LENGTH_SHORT).show();
            return false;
        }

        boolean isGeometryChanged = geometryChangedOverride != null
                ? geometryChangedOverride : geometry != null;
        //get geometry
        if (geometry == null && featureId != Constants.NOT_FOUND) {
            geometry = layer.getGeometryForId(featureId);
        }

        Intent intent;
        //check custom form
        File[] files = formFiles(layer, mFormId);
        File form = files[0];

        if (form.exists()) {
            intent = new Intent(context, FormBuilderModifyAttributesActivity.class);
            intent.putExtra(KEY_FORM_PATH, form);
            if (files[1].exists()) intent.putExtra(KEY_META_PATH, files[1]);
        } else {
            intent = new Intent(context, ModifyAttributesActivity.class);
        }

        Bundle initial = featureId == Constants.NOT_FOUND && !applyFormDraft ? initialValues : null;
        if (initial != null) intent.putExtra(FeatureTypeDefaults.INITIAL_VALUES, initial);

        intent.putExtra(KEY_LAYER_ID, layer.getId());
        intent.putExtra(KEY_FEATURE_ID, featureId);
        intent.putExtra(KEY_GEOMETRY_CHANGED, isGeometryChanged);
        if (com.nextgis.maplib.util.FieldTrace.active()) {
            long op = com.nextgis.maplib.util.FieldTrace.handoff(layer.getId(),featureId<0);
            intent.putExtra("diagnostics.form", op);
            com.nextgis.maplib.util.FieldTrace.event("form.launch","op",op,"layer",layer.getId(),"changed",isGeometryChanged,"new",featureId<0);
            com.nextgis.maplib.util.FieldTrace.point("form.outgoing",geometry,op,3857);
        }
        if (null != geometry)
            intent.putExtra(KEY_GEOMETRY, geometry);
        if (applyFormDraft) {
            intent.putExtra(FeatureFormDraftStore.KEY_APPLY_FORM_DRAFT, true);
        }

        WalkSessionStore.Snapshot session = WalkSessionStore.load(context);
        FeatureFormDraftStore.Snapshot restored = applyFormDraft ? FeatureFormDraftStore.load(context) : null;
        String pointId = null;
        if (WalkSessionStore.isCurrentMap(context, session) && session.isPointActive()
                && session.pointLayer == layer.getId() && featureId == Constants.NOT_FOUND) {
            if (applyFormDraft && (restored == null || !session.pointId.equals(restored.pointSessionId)))
                return false;
            pointId = session.pointId;
            intent.putExtra(WalkSessionStore.KEY_POINT, pointId);
        }
        if (walkSessionId != null) {
            if (!WalkSessionStore.isCurrentMap(context, session) || !walkSessionId.equals(session.id)
                    || session.phase != WalkSessionPolicy.Phase.FINISHED || session.isPointActive()
                    || session.layerId != layer.getId() || session.featureId != featureId) return false;
            intent.putExtra(WalkSessionStore.KEY_SESSION, walkSessionId);
        }
        if ((pointId != null || walkSessionId != null || initial != null) && !applyFormDraft) {
            // The geometry-to-form handoff is durable before the Activity starts. A process
            // death in that gap retains the point lock and the complete walk independently.
            FeatureFormDraftStore.Snapshot draft = new FeatureFormDraftStore.Snapshot();
            draft.layerId = layer.getId(); draft.featureId = featureId;
            draft.geometryChanged = isGeometryChanged;
            draft.geometryWkt = geometry == null ? null : geometry.toWKT(true);
            draft.pointSessionId = pointId; draft.walkSessionId = walkSessionId;
            draft.mapPath = ((IGISApplication)((Activity)context).getApplication()).getMap().getPath().getAbsolutePath();
            if (initial != null) FeatureFormDraftStore.putControlStateFromBundle(draft, initial);
            if (intent.hasExtra(KEY_FORM_PATH)) draft.formPath = ((File) intent.getSerializableExtra(KEY_FORM_PATH)).getAbsolutePath();
            if (intent.hasExtra(KEY_META_PATH)) draft.metaPath = ((File) intent.getSerializableExtra(KEY_META_PATH)).getAbsolutePath();
            if (!FeatureFormDraftStore.save(context, draft)) {
                Toast.makeText(context, R.string.walk_save_failed, Toast.LENGTH_LONG).show();
                return false;
            }
        }
        if (pointId != null && !WalkSessionStore.bindPoint(context, pointId, layer.getId(), WalkSessionStore.STAGE_FORM))
            return false;
        try {
            ((Activity) context).startActivityForResult(intent, IVectorLayerUI.MODIFY_REQUEST);
            return true;
        } catch (RuntimeException exception) {
            HyperLog.e(Constants.TAG, "Attribute form launch failed; draft retained", exception);
            Toast.makeText(context, R.string.walk_save_failed, Toast.LENGTH_LONG).show();
            return false;
        }
    }

    /** Same form/meta pair for type selection, normal launch and recovery. */
    public static File[] formFiles(VectorLayer layer, long formId) {
        String prefix = formId + "_";
        File form = new File(layer.getPath(), prefix + ConstantsUI.FILE_FORM);
        try {
            CollectorFormFileTransaction.recover(layer.getPath());
            if (!form.exists()) {
                String found = findFormJsonPrefix(layer.getPath().toString());
                if (found != null && new File(layer.getPath(), found + "_" + LayerFillService.NGFP_META).exists())
                    prefix = found + "_";
                else if (new File(layer.getPath(), LayerFillService.NGFP_META).exists()) prefix = "";
                form = new File(layer.getPath(), prefix + ConstantsUI.FILE_FORM);
            }
        } catch (Exception error) { HyperLog.exception(Constants.TAG, error); }
        return new File[]{form, new File(layer.getPath(), prefix + LayerFillService.NGFP_META)};
    }

    /** Open the attribute form and apply a previously saved crash draft. */
    public static void showEditFormFromDraft(Context context, FeatureFormDraftStore.Snapshot draft) {
        if (!isEditFormDraftRecoverable(context, draft)) {
            FeatureFormDraftStore.clear(context);
            return;
        }
        IGISApplication app = (IGISApplication) ((Activity) context).getApplication();
        ILayer layer = app.getMap().getLayerById(draft.layerId);
        VectorLayer vectorLayer = (VectorLayer) layer;
        GeoGeometry geometry = FeatureFormDraftStore.geometryFromSnapshot(draft);
        long formId = -1;
        if (draft.formPath != null) {
            File formFile = new File(draft.formPath);
            String name = formFile.getName();
            int idx = name.indexOf('_');
            if (idx > 0) {
                try {
                    formId = Long.parseLong(name.substring(0, idx));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        showEditForm(
                vectorLayer,
                context,
                draft.featureId,
                geometry,
                formId,
                true,
                draft.geometryChanged,
                draft.walkSessionId);
    }

    /**
     * Reject stale journals before showing recovery UI.  In particular, a positive feature id
     * must still identify a row; otherwise Save would execute an update that affects zero rows.
     */
    public static boolean isEditFormDraftRecoverable(
            Context context, FeatureFormDraftStore.Snapshot draft) {
        if (!(context instanceof Activity) || draft == null || !draft.isValid()) {
            return false;
        }
        IGISApplication app = (IGISApplication) ((Activity) context).getApplication();
        if (app == null || app.getMap() == null) {
            return false;
        }
        ILayer layer = app.getMap().getLayerById(draft.layerId);
        if (!(layer instanceof VectorLayer)) {
            return false;
        }
        if (draft.mapPath != null && !draft.mapPath.equals(app.getMap().getPath().getAbsolutePath())) {
            return false;
        }
        try {
            long savedId = com.nextgis.maplib.util.FeatureSaveJournal.find(
                    com.nextgis.maplib.util.DatabaseContext.getDatabaseForLayer(layer, false),
                    layer.getPath().getName(), draft.operationId);
            if (savedId != Constants.NOT_FOUND && draft.featureId != savedId) {
                draft.featureId = savedId;
                FeatureFormDraftStore.save(context, draft);
            }
        } catch (RuntimeException error) {
            HyperLog.e(Constants.TAG, "Cannot reconcile recovered form", error);
        }
        WalkSessionStore.Snapshot session = WalkSessionStore.load(context);
        if (draft.pointSessionId != null && (session == null || !draft.pointSessionId.equals(session.pointId)
                || !WalkSessionStore.isCurrentMap(context, session))) return false;
        if (draft.walkSessionId != null && (session == null || !draft.walkSessionId.equals(session.id)
                || session.phase != WalkSessionPolicy.Phase.FINISHED
                || !WalkSessionStore.isCurrentMap(context, session))) return false;
        if (draft.geometryWkt != null) {
            try {
                if (FeatureFormDraftStore.geometryFromSnapshot(draft) == null) {
                    return false;
                }
            } catch (RuntimeException error) {
                HyperLog.w(Constants.TAG, "Corrupt geometry in form draft for layer "
                        + draft.layerId, error);
                return false;
            }
        }
        if (draft.featureId != Constants.NOT_FOUND) {
            try {
                if (((VectorLayer) layer).getFeature(draft.featureId) == null) {
                    HyperLog.w(Constants.TAG, "Stale form draft for missing feature "
                            + draft.featureId + " in layer " + draft.layerId);
                    return false;
                }
            } catch (RuntimeException error) {
                // A transient provider/database error must not erase a potentially valid draft.
                HyperLog.e(Constants.TAG, "Unable to validate form draft feature "
                        + draft.featureId, error);
            }
        }
        return true;
    }


    public static String findFormJsonPrefix(String directoryPath) {
        File dir = new File(directoryPath);

        if (!dir.exists() || !dir.isDirectory()) {
            return null; // no folder or not a folder
        }

        File[] files = dir.listFiles();
        if (files == null) {
            return null;
        }

        for (File file : files) {
            if (file.isFile() && file.getName().endsWith("_form.json")) {
                String fileName = file.getName();
                return fileName.substring(0, fileName.length() - "_form.json".length());
            }
        }

        for (File file : files) {
            if (file.isFile() && file.getName().endsWith("form.json")) {
                String fileName = file.getName();
                return fileName.substring(0, fileName.length() - "form.json".length());
            }
        }

        return null; // не найден

    }

    public static void shareTrackAsGPX(NGActivity activity, String creator, String[] tracksId) {

        ExportGPXTask exportTask = new ExportGPXTask(activity, creator,
                new ArrayList<String>(Arrays.asList(tracksId)),
                false);
        exportTask.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    public static void shareLayerAsGeoJSON(Activity activity, VectorLayer layer, boolean proceedAttaches,
                                           boolean isSave, Intent outputData,
                                           boolean useAliases) {
        ExportGeoJSONTask exportTask = new ExportGeoJSONTask(activity, layer, proceedAttaches, false, isSave,
                outputData, useAliases);
        exportTask.execute();
    }

    public static String getGeometryName(Context context, int geometryType) {
        switch (geometryType) {
            case GeoConstants.GTPoint:
                return context.getString(R.string.point);
            case GeoConstants.GTMultiPoint:
                return context.getString(R.string.multi_point);
            case GeoConstants.GTLineString:
                return context.getString(R.string.linestring);
            case GeoConstants.GTMultiLineString:
                return context.getString(R.string.multi_linestring);
            case GeoConstants.GTPolygon:
                return context.getString(R.string.polygon);
            case GeoConstants.GTMultiPolygon:
                return context.getString(R.string.multi_polygon);
            default:
                return context.getString(R.string.n_a);
        }
    }



}
