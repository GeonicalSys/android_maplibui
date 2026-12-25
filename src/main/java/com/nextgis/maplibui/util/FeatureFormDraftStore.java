package com.nextgis.maplibui.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;

import com.hypertrack.hyperlog.HyperLog;
import com.nextgis.maplib.datasource.GeoGeometry;
import com.nextgis.maplib.datasource.GeoGeometryFactory;
import com.nextgis.maplib.util.Constants;
import com.nextgis.maplib.util.GeoConstants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Crash-safe unfinished attribute-form draft.
 * Process memory and Activity Bundle do not survive process death;
 * this journal keeps field control state, geometry, and form meta
 * in app-private SharedPreferences.
 */
public final class FeatureFormDraftStore {
    private static final String TAG = "FeatureFormDraftStore";
    private static final String PREFS = "feature_form_draft";
    private static final String KEY_STATE = "state_json";
    private static volatile boolean sourcePreservationFailed;
    private static final int VERSION = 1;
    private static final String BUNDLE_TYPE = "__bundle_type";
    private static final String BUNDLE_VALUE = "value";
    private static final String TYPE_BOOLEAN = "boolean";
    private static final String TYPE_INT = "int";
    private static final String TYPE_LONG = "long";
    private static final String TYPE_DOUBLE = "double";
    private static final String TYPE_STRING = "string";
    private static final String TYPE_INT_LIST = "int_list";
    private static final String TYPE_STRING_LIST = "string_list";

    public static final String KEY_APPLY_FORM_DRAFT = "apply_form_draft";

    private FeatureFormDraftStore() {
    }

    public static final class Snapshot {
        public int layerId = Constants.NOT_FOUND;
        public long featureId = Constants.NOT_FOUND;
        public String operationId = java.util.UUID.randomUUID().toString();
        /** Full immutable deployment reference; empty means no rules when this form was opened. */
        public String scriptReference;
        public String mapPath;
        public boolean geometryChanged;
        /** WKT in CRS_WEB_MERCATOR, or null */
        public String geometryWkt;
        /** Absolute form.json path when custom form was used */
        public String formPath;
        public String metaPath;
        /** Session identities prevent a restored/late form from unlocking another walk. */
        public String pointSessionId;
        public String walkSessionId;
        /** Control saved-state bundle encoded as JSON */
        public JSONObject controlState = new JSONObject();
        /** Pending local photo paths/URIs (AttachInfo.oldAttachString) */
        public List<String> photoPaths = new ArrayList<>();
        public long updatedAtMs;

        public boolean isValid() {
            return layerId != Constants.NOT_FOUND && controlState != null && photoPaths != null;
        }
    }

    public static synchronized boolean save(Context context, Snapshot snapshot) {
        if (context == null || snapshot == null || !snapshot.isValid()) {
            return false;
        }
        try {
            JSONObject encoded = encode(snapshot);
            String existing;
            try {existing=preferences(context).getString(KEY_STATE, null);}
            catch(ClassCastException error) {
                if(!DraftQuarantineStore.preservePreferences(context,"invalid_preference_type")
                        ||!preferences(context).edit().remove(KEY_STATE).commit())return false;
                existing=null;
            }
            if (existing != null) {
                try {
                    JSONObject previous = new JSONObject(existing);
                    Snapshot prior = decode(previous);
                    if (prior == null || !prior.isValid()) {
                        if (!DraftQuarantineStore.preserve(context, existing, "invalid_before_replace")) return false;
                    } else if (!prior.operationId.equals(snapshot.operationId)) {
                        if (!DraftQuarantineStore.preserve(context, existing, "replaced_operation")) return false;
                    }
                    previous.remove("updated_at");
                    encoded.remove("updated_at");
                    if (previous.toString().equals(encoded.toString())) return true;
                } catch (JSONException error) {
                    if (!DraftQuarantineStore.preserve(context, existing, "unreadable_before_replace")) return false;
                }
            }
            snapshot.updatedAtMs = System.currentTimeMillis();
            boolean committed = preferences(context).edit()
                    .putString(KEY_STATE, encode(snapshot).toString())
                    .commit();
            if(committed)sourcePreservationFailed=false;
            if (!committed) {
                Log.e(TAG, "Failed to commit form draft");
                HyperLog.e(Constants.TAG, "FormDraft commit failed layer=" + snapshot.layerId
                        + " feature=" + snapshot.featureId);
            } else {
                HyperLog.v(Constants.TAG, "FormDraft saved layer=" + snapshot.layerId
                        + " feature=" + snapshot.featureId
                        + " controls=" + snapshot.controlState.length()
                        + " photos=" + snapshot.photoPaths.size()
                        + " geometry=" + (snapshot.geometryWkt != null));
            }
            return committed;
        } catch (JSONException e) {
            Log.e(TAG, "Failed to encode form draft", e);
            HyperLog.e(Constants.TAG, "FormDraft encode failed: " + e.getMessage(), e);
            return false;
        } catch (RuntimeException error) {
            Log.e(TAG,"Cannot persist draft; source retained");return false;
        }
    }

    public static synchronized Snapshot load(Context context) {
        if (context == null) {
            return null;
        }
        String value=null;
        try {
            value=preferences(context).getString(KEY_STATE,null);
            if(value==null)return null;
            Snapshot snapshot = decode(new JSONObject(value));
            if (snapshot == null || !snapshot.isValid()) {
                Log.e(TAG, "Invalid form draft; preserving original");
                if (DraftQuarantineStore.preserve(context, value, "invalid_checkpoint")) clearInternal(context, null);
                return null;
            }
            HyperLog.v(Constants.TAG, "FormDraft loaded layer=" + snapshot.layerId
                    + " feature=" + snapshot.featureId
                    + " ageMs=" + Math.max(0L, System.currentTimeMillis() - snapshot.updatedAtMs)
                    + " controls=" + snapshot.controlState.length()
                    + " photos=" + snapshot.photoPaths.size());
            return snapshot;
        } catch (JSONException e) {
            Log.e(TAG, "Corrupt form draft; preserving original", e);
            if (DraftQuarantineStore.preserve(context, value, "unreadable_checkpoint")) clearInternal(context, null);
            return null;
        } catch(RuntimeException error) {
            Log.e(TAG,"Unreadable draft preferences; source retained");
            if(DraftQuarantineStore.preservePreferences(context,"unreadable_preferences"))clearInternal(context,null);
            return null;
        }
    }

    static synchronized String operationForArchive(Context context, String workspace) {
        try {
            String raw = preferences(context).getString(KEY_STATE, null);
            if (raw == null) return "";
            JSONObject draft = new JSONObject(raw);
            return workspace.equals(draft.optString("map_path")) ? draft.optString("operation_id") : "";
        } catch (JSONException | ClassCastException invalid) {
            // An unreadable journal must neither prevent a backup nor be overwritten by it.
            return "";
        }
    }

    static synchronized void recordArchiveBinding(Context context,
            com.nextgis.maplib.map.MapContentProviderHelper map, JSONObject local) throws JSONException {
        String workspace = local.getString("workspace");
        String operation = operationForArchive(context, workspace);
        if (operation.isEmpty()) return;
        JSONObject draft = new JSONObject(preferences(context).getString(KEY_STATE, ""));
        com.nextgis.maplib.api.ILayer layer = map.getLayerById(draft.optInt("layer_id", Constants.NOT_FOUND));
        if (!(layer instanceof com.nextgis.maplib.map.VectorLayer)) return;
        File folder = layer.getPath();
        String prefix = workspace + File.separator;
        if (!folder.getAbsolutePath().startsWith(prefix)) return;
        local.put("draft_layer", folder.getAbsolutePath().substring(prefix.length()));
        local.put("draft_operation", operation);
    }

    static int recoveredLayerId(File original, File restored, String relative, int previous)
            throws IOException {
        // Table derives every layer ID from its absolute File. A copy has a new workspace.
        File target = new File(restored, relative);
        if (relative.isEmpty() || new File(relative).isAbsolute()
                || (new File(original, relative).hashCode() & 0x7fffffff) != previous
                || !target.getAbsoluteFile().equals(target.getCanonicalFile())
                || !target.getCanonicalPath().startsWith(restored.getCanonicalPath() + File.separator)
                || !target.isDirectory() || !new File(target, "config.json").isFile()) {
            throw new IOException("Unverified draft layer in recovery copy");
        }
        return target.hashCode() & 0x7fffffff;
    }

    static synchronized void rebindRecovered(Context context, JSONObject local,
            File restored) throws IOException, JSONException {
        String source = local.getString("workspace");
        String operation = local.optString("draft_operation", "");
        if (!local.has("draft_layer")) return;
        if (operation.isEmpty() || !operation.equals(operationForArchive(context, source))) return;
        SharedPreferences store = preferences(context);
        JSONObject draft = new JSONObject(store.getString(KEY_STATE, ""));
        File original = new File(source);
        if (!java.nio.file.Files.notExists(original.toPath(), java.nio.file.LinkOption.NOFOLLOW_LINKS)) return;
        // Resolve the complete set before publishing any changes to the live journal.
        // Keep the operation, geometry, control bundle, pin and original edit time.
        draft.put("layer_id", recoveredLayerId(original, restored,
                local.getString("draft_layer"), draft.getInt("layer_id")));
        for (String key : new String[]{"form_path", "meta_path"}) {
            if (!draft.isNull(key)) draft.put(key, recoveredPath(original, restored, draft.getString(key)));
        }
        JSONArray photos = draft.optJSONArray("photo_paths");
        if (photos != null) {
            for (int i = 0; i < photos.length(); i++) {
                if (!photos.isNull(i)) photos.put(i, recoveredPath(original, restored, photos.getString(i)));
            }
        }
        draft.put("map_path", restored.getAbsolutePath());
        if (!store.edit().putString(KEY_STATE, draft.toString()).commit())
            throw new IOException("Unable to bind the saved form to the recovery copy");
    }

    static String recoveredPath(File original, File restored, String path) throws IOException {
        boolean fileUri = path.startsWith("file://");
        String local = fileUri ? android.net.Uri.parse(path).getPath() : path;
        String prefix = original.getAbsolutePath() + File.separator;
        // Camera content URIs and files outside the project belong to their original provider.
        if (local == null || !local.startsWith(prefix)) return path;
        File target = new File(restored, local.substring(prefix.length()));
        if (!target.getAbsoluteFile().equals(target.getCanonicalFile())
                || !target.getCanonicalPath().startsWith(restored.getCanonicalPath() + File.separator)
                || !target.isFile()) {
            throw new IOException("Missing or unsafe draft file in recovery copy");
        }
        return fileUri ? android.net.Uri.fromFile(target).toString() : target.getAbsolutePath();
    }

    public static boolean hasAnyDraft(Context context) {
        return load(context) != null;
    }

    public static boolean hasDraft(Context context, int layerId, long featureId) {
        Snapshot snapshot = load(context);
        return snapshot != null
                && snapshot.layerId == layerId
                && snapshot.featureId == featureId;
    }

    public static void clear(Context context) {
        clearInternal(context, null);
    }

    public static boolean clearOwned(Context context, String operationId) {
        return operationId != null && clearInternal(context, operationId);
    }

    private static synchronized boolean clearInternal(Context context, String operationId) {
        if (context != null) {
            Snapshot released = null;
            String raw=null;
            try {
                raw = preferences(context).getString(KEY_STATE, null);
                if (raw != null) released = decode(new JSONObject(raw));
                if(raw!=null&&(released==null||!released.isValid())
                        &&!DraftQuarantineStore.preserve(context,raw,"invalid_before_clear"))return false;
            } catch (JSONException ignored) {
                if (operationId != null) return false;
                if(raw!=null&&!DraftQuarantineStore.preserve(context,raw,"unreadable_before_clear"))return false;
            } catch(RuntimeException error) {
                if(operationId!=null||!DraftQuarantineStore.preservePreferences(context,"unreadable_preferences_before_clear"))return false;
            }
            if (operationId != null && raw != null && (released == null || !operationId.equals(released.operationId))) return false;
            // Automatic recovery rejection also uses generic clear for structurally valid
            // drafts whose layer/feature/session no longer exists. Preserve those bytes too.
            if(operationId==null&&raw!=null&&!DraftQuarantineStore.preserve(context,raw,"before_unowned_clear")) {
                sourcePreservationFailed=true;return false;
            }
            if(operationId==null&&released!=null&&released.mapPath!=null) {
                com.nextgis.maplib.map.MapBase active=com.nextgis.maplib.map.MapBase.getActiveInstance();
                try {
                    if(active!=null&&!active.getPath().getCanonicalPath().equals(new java.io.File(released.mapPath).getCanonicalPath())
                            &&!DraftQuarantineStore.preserve(context,raw,"foreign_workspace_clear"))return false;
                }catch(java.io.IOException error) {return false;}
            }
            boolean existed = preferences(context).contains(KEY_STATE);
            if (!preferences(context).edit().remove(KEY_STATE).commit()) {
                Log.e(TAG, "Failed to clear form draft");
                HyperLog.e(Constants.TAG, "FormDraft clear failed");
                return false;
            } else if (existed) {
                sourcePreservationFailed=false;
                releaseUploadHold(context, released);
                HyperLog.v(Constants.TAG, "FormDraft cleared");
            }
            return true;
        }
        return false;
    }

    public static synchronized boolean retryQuarantined(Context context, String id) {
        if (preferences(context).contains(KEY_STATE)) return false;
        try {
            Snapshot snapshot = decode(new JSONObject(DraftQuarantineStore.original(context, id)));
            if (snapshot == null || !snapshot.isValid() || snapshot.mapPath == null) return false;
            com.nextgis.maplib.map.MapBase map = com.nextgis.maplib.map.MapBase.getActiveInstance();
            if (map == null || !map.getPath().getCanonicalPath().equals(new java.io.File(snapshot.mapPath).getCanonicalPath())
                    || map.getLayerById(snapshot.layerId) == null) return false;
            if (!save(context, snapshot)) return false;
            try {DraftQuarantineStore.recovered(context,id);}
            catch(Exception error) {Log.w(TAG,"Draft restored; quarantine status could not be updated");}
            return true;
        } catch (Exception error) { Log.w(TAG, "Quarantined draft could not be recovered", error); return false; }
    }

    /** Failure to create quarantine must remain visible and exportable without clearing source. */
    public static synchronized boolean hasUnreadableSource(Context context) {
        try {
            String raw=preferences(context).getString(KEY_STATE,null);
            if(raw==null)return false;
            Snapshot value=decode(new JSONObject(raw));return sourcePreservationFailed||value==null||!value.isValid();
        }catch(JSONException|RuntimeException error) {return true;}
    }

    public static synchronized void exportUnreadableSource(Context context,java.io.OutputStream output) throws java.io.IOException {
        if(!hasUnreadableSource(context))throw new java.io.IOException("No unreadable source checkpoint");
        try(java.util.zip.ZipOutputStream zip=new java.util.zip.ZipOutputStream(output)) {
            Object raw=null;
            try {raw=preferences(context).getAll().get(KEY_STATE);}catch(RuntimeException unavailable) { }
            boolean wrote=false;
            if(raw!=null) {
                zip.putNextEntry(new java.util.zip.ZipEntry("source-value.txt"));
                java.io.Writer text=new java.io.OutputStreamWriter(zip,java.nio.charset.StandardCharsets.UTF_8);
                String value=raw.toString();
                for(int start=0;start<value.length();start+=4096) {
                    if(Thread.currentThread().isInterrupted())throw new java.io.InterruptedIOException("Draft export cancelled");
                    text.write(value,start,Math.min(4096,value.length()-start));
                }
                text.flush();zip.closeEntry();
                wrote=true;
            }
            java.io.File file=new java.io.File(context.getApplicationInfo().dataDir,"shared_prefs/"+PREFS+".xml");
            if(file.isFile()&&!java.nio.file.Files.isSymbolicLink(file.toPath())) {
                zip.putNextEntry(new java.util.zip.ZipEntry("source-preferences.xml"));
                java.nio.file.Files.copy(file.toPath(),zip);zip.closeEntry();
                wrote=true;
            }
            if(!wrote)throw new java.io.IOException("Original checkpoint source is unavailable");
            zip.finish();
        }
    }

    private static void releaseUploadHold(Context context, Snapshot snapshot) {
        if (snapshot == null || snapshot.mapPath == null) return;
        com.nextgis.maplib.map.MapBase map = com.nextgis.maplib.map.MapBase.getActiveInstance();
        try {
            if (map == null || !map.getPath().getCanonicalPath().equals(
                    new java.io.File(snapshot.mapPath).getCanonicalPath())) return;
            com.nextgis.maplib.api.ILayer layer = map.getLayerById(snapshot.layerId);
            if (!(layer instanceof com.nextgis.maplib.map.VectorLayer)) return;
            com.nextgis.maplib.util.FeatureSaveJournal.releaseUpload(
                    com.nextgis.maplib.util.DatabaseContext.getDatabaseForLayer(layer, false),
                    layer.getPath().getName(), snapshot.operationId);
            ((com.nextgis.maplib.api.IGISApplication) context.getApplicationContext()).onLocalChangesCommitted(map);
        } catch (java.io.IOException | RuntimeException error) {
            Log.w(TAG, "Form is cleared; upload hold retained for recovery", error);
        }
    }

    public static void discard(Context context) {
        Snapshot snapshot = load(context);
        clear(context);
        if (snapshot != null) WalkSessionStore.endPoint(context, snapshot.pointSessionId);
    }

    public static GeoGeometry geometryFromSnapshot(Snapshot snapshot) {
        if (snapshot == null || snapshot.geometryWkt == null || snapshot.geometryWkt.length() == 0) {
            return null;
        }
        return GeoGeometryFactory.fromWKT(snapshot.geometryWkt, GeoConstants.CRS_WEB_MERCATOR);
    }

    public static Bundle controlStateToBundle(Snapshot snapshot) {
        Bundle bundle = new Bundle();
        if (snapshot == null || snapshot.controlState == null) {
            return bundle;
        }
        Iterator<String> keys = snapshot.controlState.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            try {
                Object value = snapshot.controlState.get(key);
                if (value == null || value == JSONObject.NULL) {
                    continue;
                }
                if (value instanceof JSONObject
                        && ((JSONObject) value).has(BUNDLE_TYPE)) {
                    putTypedBundleValue(bundle, key, (JSONObject) value);
                    continue;
                }
                // Backward compatibility for drafts written before typed Bundle encoding.
                if (value instanceof Boolean) {
                    bundle.putBoolean(key, (Boolean) value);
                } else if (value instanceof Integer) {
                    bundle.putInt(key, (Integer) value);
                } else if (value instanceof Long) {
                    bundle.putLong(key, (Long) value);
                } else if (value instanceof Double) {
                    bundle.putDouble(key, (Double) value);
                } else if (value instanceof JSONArray) {
                    JSONArray array = (JSONArray) value;
                    ArrayList<String> strings = new ArrayList<>();
                    ArrayList<Integer> ints = new ArrayList<>();
                    boolean allInt = true;
                    boolean allString = true;
                    for (int i = 0; i < array.length(); i++) {
                        Object item = array.opt(i);
                        if (item instanceof Integer) {
                            ints.add((Integer) item);
                            allString = false;
                        } else if (item instanceof Number && !(item instanceof Double)) {
                            ints.add(((Number) item).intValue());
                            allString = false;
                        } else {
                            allInt = false;
                            strings.add(item == null || item == JSONObject.NULL ? null : String.valueOf(item));
                        }
                    }
                    if (allInt) {
                        bundle.putIntegerArrayList(key, ints);
                    } else if (allString) {
                        bundle.putStringArrayList(key, strings);
                    }
                } else {
                    bundle.putString(key, String.valueOf(value));
                }
            } catch (JSONException ignored) {
            }
        }
        return bundle;
    }

    private static void putTypedBundleValue(Bundle bundle, String key, JSONObject encoded)
            throws JSONException {
        String type = encoded.getString(BUNDLE_TYPE);
        switch (type) {
            case TYPE_BOOLEAN:
                bundle.putBoolean(key, encoded.getBoolean(BUNDLE_VALUE));
                break;
            case TYPE_INT:
                bundle.putInt(key, encoded.getInt(BUNDLE_VALUE));
                break;
            case TYPE_LONG:
                bundle.putLong(key, encoded.getLong(BUNDLE_VALUE));
                break;
            case TYPE_DOUBLE:
                bundle.putDouble(key, encoded.getDouble(BUNDLE_VALUE));
                break;
            case TYPE_STRING:
                bundle.putString(key, encoded.isNull(BUNDLE_VALUE)
                        ? null : encoded.getString(BUNDLE_VALUE));
                break;
            case TYPE_INT_LIST: {
                JSONArray array = encoded.getJSONArray(BUNDLE_VALUE);
                ArrayList<Integer> values = new ArrayList<>();
                for (int i = 0; i < array.length(); i++) {
                    values.add(array.getInt(i));
                }
                bundle.putIntegerArrayList(key, values);
                break;
            }
            case TYPE_STRING_LIST: {
                JSONArray array = encoded.getJSONArray(BUNDLE_VALUE);
                ArrayList<String> values = new ArrayList<>();
                for (int i = 0; i < array.length(); i++) {
                    values.add(array.isNull(i) ? null : array.getString(i));
                }
                bundle.putStringArrayList(key, values);
                break;
            }
            default:
                break;
        }
    }

    public static void putControlStateFromBundle(Snapshot snapshot, Bundle outState) {
        if (snapshot == null || outState == null) {
            return;
        }
        snapshot.controlState = bundleToJson(outState);
    }

    static JSONObject encode(Snapshot snapshot) throws JSONException {
        JSONObject root = new JSONObject();
        root.put("version", VERSION);
        root.put("layer_id", snapshot.layerId);
        root.put("feature_id", snapshot.featureId);
        root.put("operation_id", snapshot.operationId);
        root.put("script_reference", snapshot.scriptReference);
        root.put("map_path", snapshot.mapPath);
        root.put("geometry_changed", snapshot.geometryChanged);
        root.put("point_session_id", snapshot.pointSessionId);
        root.put("walk_session_id", snapshot.walkSessionId);
        root.put("geometry_wkt",
                snapshot.geometryWkt != null ? snapshot.geometryWkt : JSONObject.NULL);
        root.put("form_path", snapshot.formPath != null ? snapshot.formPath : JSONObject.NULL);
        root.put("meta_path", snapshot.metaPath != null ? snapshot.metaPath : JSONObject.NULL);
        root.put("updated_at", snapshot.updatedAtMs);
        root.put("control_state",
                snapshot.controlState != null ? snapshot.controlState : new JSONObject());
        JSONArray photos = new JSONArray();
        if (snapshot.photoPaths != null) {
            for (String path : snapshot.photoPaths) {
                photos.put(path != null ? path : JSONObject.NULL);
            }
        }
        root.put("photo_paths", photos);
        return root;
    }

    static Snapshot decode(JSONObject root) throws JSONException {
        if (root == null || root.optInt("version", -1) != VERSION) {
            return null;
        }
        Snapshot snapshot = new Snapshot();
        snapshot.layerId = root.optInt("layer_id", Constants.NOT_FOUND);
        snapshot.featureId = root.optLong("feature_id", Constants.NOT_FOUND);
        snapshot.operationId = root.optString("operation_id", snapshot.operationId);
        snapshot.scriptReference = root.optString("script_reference", null);
        snapshot.mapPath = root.optString("map_path", null);
        snapshot.geometryChanged = root.optBoolean("geometry_changed", false);
        snapshot.pointSessionId = root.optString("point_session_id", null);
        snapshot.walkSessionId = root.optString("walk_session_id", null);
        snapshot.geometryWkt = root.isNull("geometry_wkt") ? null : root.optString("geometry_wkt", null);
        snapshot.formPath = root.isNull("form_path") ? null : root.optString("form_path", null);
        snapshot.metaPath = root.isNull("meta_path") ? null : root.optString("meta_path", null);
        snapshot.updatedAtMs = root.optLong("updated_at", 0L);
        JSONObject control = root.optJSONObject("control_state");
        snapshot.controlState = control != null ? control : new JSONObject();
        snapshot.photoPaths = new ArrayList<>();
        JSONArray photos = root.optJSONArray("photo_paths");
        if (photos != null) {
            for (int i = 0; i < photos.length(); i++) {
                snapshot.photoPaths.add(photos.isNull(i) ? null : photos.optString(i, null));
            }
        }
        return snapshot;
    }

    private static JSONObject bundleToJson(Bundle bundle) {
        JSONObject json = new JSONObject();
        if (bundle == null) {
            return json;
        }
        for (String key : bundle.keySet()) {
            Object value = bundle.get(key);
            try {
                JSONObject encoded = encodeBundleValue(value);
                if (encoded != null) {
                    json.put(key, encoded);
                }
            } catch (JSONException ignored) {
            }
        }
        return json;
    }

    /**
     * Preserve Bundle numeric types explicitly: JSONObject parses a small Long as Integer, while
     * controls such as Counter restore it with Bundle.getLong().  Unsupported Parcelable lists
     * are intentionally skipped; pending photos have their own path journal.
     */
    static JSONObject encodeBundleValue(Object value) throws JSONException {
        JSONObject encoded = new JSONObject();
        if (value == null) {
            encoded.put(BUNDLE_TYPE, TYPE_STRING);
            encoded.put(BUNDLE_VALUE, JSONObject.NULL);
            return encoded;
        }
        if (value instanceof Boolean) {
            encoded.put(BUNDLE_TYPE, TYPE_BOOLEAN);
            encoded.put(BUNDLE_VALUE, value);
            return encoded;
        }
        if (value instanceof Integer) {
            encoded.put(BUNDLE_TYPE, TYPE_INT);
            encoded.put(BUNDLE_VALUE, value);
            return encoded;
        }
        if (value instanceof Long) {
            encoded.put(BUNDLE_TYPE, TYPE_LONG);
            encoded.put(BUNDLE_VALUE, value);
            return encoded;
        }
        if (value instanceof Double || value instanceof Float) {
            encoded.put(BUNDLE_TYPE, TYPE_DOUBLE);
            encoded.put(BUNDLE_VALUE, ((Number) value).doubleValue());
            return encoded;
        }
        if (value instanceof String || value instanceof CharSequence) {
            encoded.put(BUNDLE_TYPE, TYPE_STRING);
            encoded.put(BUNDLE_VALUE, value.toString());
            return encoded;
        }
        if (value instanceof ArrayList) {
            List<?> list = (List<?>) value;
            // An empty Bundle list has no runtime element type.  Persisting it as an integer
            // list can corrupt an originally Parcelable list (for example attached_images).
            // Empty lists carry no user state, so omitting them is lossless.
            if (list.isEmpty()) {
                return null;
            }
            boolean allInts = true;
            boolean allStrings = true;
            for (Object item : list) {
                allInts &= item instanceof Integer;
                allStrings &= item == null || item instanceof String
                        || item instanceof CharSequence;
            }
            if (!allInts && !allStrings) {
                return null;
            }
            JSONArray array = new JSONArray();
            for (Object item : list) {
                array.put(item == null ? JSONObject.NULL : item.toString());
            }
            if (allInts) {
                array = new JSONArray();
                for (Object item : list) {
                    array.put(item);
                }
                encoded.put(BUNDLE_TYPE, TYPE_INT_LIST);
            } else {
                encoded.put(BUNDLE_TYPE, TYPE_STRING_LIST);
            }
            encoded.put(BUNDLE_VALUE, array);
            return encoded;
        }
        return null;
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
