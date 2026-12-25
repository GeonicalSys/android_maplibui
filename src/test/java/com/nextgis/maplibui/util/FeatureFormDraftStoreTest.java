package com.nextgis.maplibui.util;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class FeatureFormDraftStoreTest {
    @org.junit.Rule public org.junit.rules.TemporaryFolder folder = new org.junit.rules.TemporaryFolder();

    @Test public void restoredLayerUsesTheNewWorkspaceAndRequiresTheExactOldLayer() throws Exception {
        java.io.File src = new java.io.File(folder.getRoot().getCanonicalFile(), "gone");
        java.io.File dst = folder.newFolder("recovered").getCanonicalFile();
        java.io.File layer = folder.newFolder("recovered", "points").getCanonicalFile();
        folder.newFile("recovered/points/config.json");
        int old = new java.io.File(src, "points").hashCode() & 0x7fffffff;
        assertEquals(layer.hashCode() & 0x7fffffff,
                FeatureFormDraftStore.recoveredLayerId(src, dst, "points", old));
        for (String bad : new String[]{"other", "../recovered/points", "points"}) {
            int id = new java.io.File(src, bad).hashCode() & 0x7fffffff;
            try {
                FeatureFormDraftStore.recoveredLayerId(src, dst, bad, bad.equals("points") ? id ^ 1 : id);
                org.junit.Assert.fail("Missing, escaped or different draft layer accepted");
            } catch (java.io.IOException expected) { }
        }
    }

    @Test public void recoveryRebasesOnlyExistingFilesWithinTheExactSource() throws Exception {
        java.io.File root = folder.getRoot().getCanonicalFile();
        java.io.File source = new java.io.File(root, "old");
        java.io.File destination = folder.newFolder("copy").getCanonicalFile();
        java.io.File form = folder.newFile("copy/form.json").getCanonicalFile();
        String old = new java.io.File(source, "form.json").getPath();
        assertEquals(form.getPath(), FeatureFormDraftStore.recoveredPath(source, destination, old));
        for (String kept : new String[]{"content://media/photo/123", old.replace("old", "old-other")}) {
            assertEquals(kept, FeatureFormDraftStore.recoveredPath(source, destination, kept));
        }
        for (String bad : new String[]{"missing", "../copy/form.json", "../outside"}) {
            try {
                FeatureFormDraftStore.recoveredPath(source, destination, new java.io.File(source, bad).getPath());
                org.junit.Assert.fail("Missing or escaped file accepted");
            } catch (java.io.IOException expected) { }
        }
    }

    @Test
    public void roundTripPreservesCrashRecoveryIdentityAndPayload() throws Exception {
        FeatureFormDraftStore.Snapshot source = new FeatureFormDraftStore.Snapshot();
        source.layerId = 17;
        source.featureId = 4_294_967_300L;
        source.geometryChanged = true;
        source.geometryWkt = "LINESTRING (1 2, 3 4)";
        source.formPath = "C:/forms/roads_form.json";
        source.metaPath = "C:/forms/roads_meta.json";
        source.pointSessionId = "point-owner";
        source.walkSessionId = "finished-walk-owner";
        source.updatedAtMs = 123_456_789L;
        source.photoPaths = Arrays.asList("C:/photos/one.jpg", "content://photos/two");
        source.controlState = new JSONObject()
                .put("counter", new JSONObject()
                        .put("__bundle_type", "long")
                        .put("value", 7L))
                .put("choices", new JSONObject()
                        .put("__bundle_type", "int_list")
                        .put("value", new JSONArray().put(2).put(5)));

        FeatureFormDraftStore.Snapshot restored = FeatureFormDraftStore.decode(
                new JSONObject(FeatureFormDraftStore.encode(source).toString()));

        assertNotNull(restored);
        assertEquals(source.layerId, restored.layerId);
        assertEquals(source.featureId, restored.featureId);
        assertEquals(source.geometryChanged, restored.geometryChanged);
        assertEquals(source.geometryWkt, restored.geometryWkt);
        assertEquals(source.formPath, restored.formPath);
        assertEquals(source.metaPath, restored.metaPath);
        assertEquals(source.pointSessionId, restored.pointSessionId);
        assertEquals(source.walkSessionId, restored.walkSessionId);
        assertEquals(source.updatedAtMs, restored.updatedAtMs);
        assertEquals(source.photoPaths, restored.photoPaths);
        assertEquals("long",
                restored.controlState.getJSONObject("counter").getString("__bundle_type"));
        assertEquals(2,
                restored.controlState.getJSONObject("choices").getJSONArray("value").length());
    }

    @Test
    public void rejectsUnknownVersion() throws Exception {
        JSONObject unsupported = new JSONObject()
                .put("version", 999)
                .put("layer_id", 17);

        assertNull(FeatureFormDraftStore.decode(unsupported));
    }

    @Test
    public void defaultSnapshotIsNotRecoverable() {
        assertFalse(new FeatureFormDraftStore.Snapshot().isValid());
    }

    @Test
    public void typedBundleEncodingDoesNotNarrowLongOrGuessEmptyListType() throws Exception {
        JSONObject encodedLong = FeatureFormDraftStore.encodeBundleValue(7L);
        JSONObject encodedInts = FeatureFormDraftStore.encodeBundleValue(
                new ArrayList<>(Arrays.asList(2, 5)));

        assertEquals("long", encodedLong.getString("__bundle_type"));
        assertEquals(7L, encodedLong.getLong("value"));
        assertEquals("int_list", encodedInts.getString("__bundle_type"));
        assertEquals(5, encodedInts.getJSONArray("value").getInt(1));
        assertNull(FeatureFormDraftStore.encodeBundleValue(new ArrayList<>()));
    }
}
