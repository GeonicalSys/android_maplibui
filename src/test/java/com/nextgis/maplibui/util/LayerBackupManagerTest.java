package com.nextgis.maplibui.util;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import java.util.zip.ZipEntry;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LayerBackupManagerTest {
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test public void shareDoesNotBlockTheOwnerOrScheduleADuplicateArchive() throws Exception {
        Thread caller = Thread.currentThread();
        var steps = new java.util.concurrent.LinkedBlockingQueue<Runnable>();
        var worker = new java.util.concurrent.atomic.AtomicReference<Thread>();
        var returned = new java.util.concurrent.atomic.AtomicReference<File>();
        var error = new java.util.concurrent.atomic.AtomicReference<Exception>();
        File original = temporaryFolder.newFile("source.zip");
        assertTrue(LayerBackupManager.prepareShare(() -> {
            worker.set(Thread.currentThread());
            return original;
        }, steps::add, (file, failure) -> { returned.set(file); error.set(failure); }));
        Runnable first = steps.poll(5, java.util.concurrent.TimeUnit.SECONDS);
        org.junit.Assert.assertNotNull(first);
        org.junit.Assert.assertNotSame(worker.get(), caller);
        org.junit.Assert.assertNull(returned.get());
        assertFalse(LayerBackupManager.prepareShare(() -> original, steps::add, (file, failure) -> {}));
        first.run();
        org.junit.Assert.assertSame(original, returned.get());
        org.junit.Assert.assertNull(error.get());
        IOException disk = new IOException("full");
        assertTrue(LayerBackupManager.prepareShare(() -> { throw disk; }, steps::add,
                (file, failure) -> { returned.set(file); error.set(failure); }));
        steps.poll(5, java.util.concurrent.TimeUnit.SECONDS).run();
        org.junit.Assert.assertSame(disk, error.get());
        org.junit.Assert.assertNull(returned.get());
    }

    @Test public void shareExcludesIncompleteBackupsAndDoesNotReplaceReadyZipOnFailure() throws Exception {
        File root = temporaryFolder.newFolder("snapshots");
        File temp = temporaryFolder.newFolder("out");
        File nested = writeZip(root, "point.zip", 80);
        writeZip(root, "unsealed.partial", 11);
        File zip = LayerBackupManager.writeShareArchive(root, temp);
        byte[] original = java.nio.file.Files.readAllBytes(zip.toPath());
        try (ZipFile z = new ZipFile(zip)) {
            assertEquals(1, z.size());
            try (var stream = z.getInputStream(z.getEntry(nested.getName()))) {
                org.junit.Assert.assertArrayEquals(java.nio.file.Files.readAllBytes(nested.toPath()), stream.readAllBytes());
            }
        }
        try {
            LayerBackupManager.writeShareArchive(nested, temp);
            org.junit.Assert.fail("Not a readable directory");
        } catch (IOException expected) { }
        org.junit.Assert.assertArrayEquals(original, java.nio.file.Files.readAllBytes(zip.toPath()));
        assertEquals(1, temp.listFiles().length);
        assertTrue(nested.isFile());
    }

    @Test
    public void backupFeatures_rejectsInvalidLayer() {
        LayerBackupManager.BackupResult result = LayerBackupManager.backupFeatures(
                null, null, Arrays.asList(1L),
                LayerBackupManager.REASON_MANUAL_FEATURE_DELETE);
        assertFalse(result.isSuccess());

        result = LayerBackupManager.backupFeatures(
                null, null, Collections.<Long>emptyList(),
                LayerBackupManager.REASON_MANUAL_FEATURE_DELETE);
        assertFalse(result.isSuccess());
    }

    @Test
    public void enforceBackupQuota_deletesOldestFirst() throws Exception {
        File root = temporaryFolder.newFolder("LayerBackups");
        File oldest = writeZip(root, "a_old.zip", 40);
        Thread.sleep(30);
        writeZip(root, "b_mid.zip", 40);
        Thread.sleep(30);
        File newest = writeZip(root, "c_new.zip", 40);

        int deleted = LayerBackupManager.enforceBackupQuotaOnRoot(root, 50L, newest);
        assertTrue(deleted >= 1);
        assertFalse(oldest.exists());
        assertTrue(newest.exists());
        assertTrue(com.nextgis.maplib.util.FileUtil.getDirectorySize(root) <= 80L);
    }

    @Test
    public void enforceBackupQuota_skipsProtectWhileOlderRemain() throws Exception {
        File root = temporaryFolder.newFolder("quota");
        File older = writeZip(root, "older.zip", 30);
        Thread.sleep(30);
        File protect = writeZip(root, "protect.zip", 30);

        int deleted = LayerBackupManager.enforceBackupQuotaOnRoot(root, 10L, protect);
        assertEquals(1, deleted);
        assertFalse(older.exists());
        assertTrue(protect.exists());
    }

    @Test
    public void enforceBackupQuota_noOpWhenUnderLimit() throws Exception {
        File root = temporaryFolder.newFolder("under");
        File only = writeZip(root, "only.zip", 20);
        int deleted = LayerBackupManager.enforceBackupQuotaOnRoot(root, 100L, only);
        assertEquals(0, deleted);
        assertTrue(only.exists());
    }

    @Test
    public void writeLocalAttachmentFiles_archivesOnlyFilesPresentOnDevice() throws Exception {
        File layer = temporaryFolder.newFolder("layer");
        File selectedFeature = new File(layer, "10");
        File otherFeature = new File(layer, "20");
        assertTrue(selectedFeature.mkdir());
        assertTrue(otherFeature.mkdir());
        writeFile(selectedFeature, "5", 12);
        writeFile(selectedFeature, "META", 8);
        writeFile(otherFeature, "6", 10);

        File archive = temporaryFolder.newFile("attachments.zip");
        Set<Long> selectedIds = new HashSet<>(Collections.singletonList(10L));
        try (ZipOutputStream output = new ZipOutputStream(new FileOutputStream(archive))) {
            LayerBackupManager.writeLocalAttachmentFiles(output, layer, selectedIds);
        }

        try (ZipFile zip = new ZipFile(archive)) {
            assertTrue(zip.getEntry("attachments/10/5") != null);
            assertTrue(zip.getEntry("attachments/10/META") != null);
            assertTrue(zip.getEntry("attachments/20/6") == null);
        }
    }

    @Test public void incompleteArchiveIsNeverCommitted() throws Exception {
        File partial = temporaryFolder.newFile("incomplete.partial");
        try (ZipOutputStream output = new ZipOutputStream(new FileOutputStream(partial))) {
            output.putNextEntry(new ZipEntry("manifest.json"));
            output.write("{}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            output.closeEntry();
        }
        try {
            LayerBackupManager.commitArchive(partial);
            throw new AssertionError("Incomplete archive accepted");
        } catch (IOException expected) { }
        assertFalse(new File(partial.getParentFile(), "incomplete.zip").exists());
    }

    @Test public void archiveCommitNeverOverwritesAnEarlierBackup() throws Exception {
        File partial = completeArchive("collision.partial");
        File earlier = writeZip(partial.getParentFile(), "collision.zip", 37);
        try {
            LayerBackupManager.commitArchive(partial);
            throw new AssertionError("Earlier backup overwritten");
        } catch (java.nio.file.FileAlreadyExistsException expected) { }
        assertEquals(37, earlier.length());
        assertTrue(partial.exists());
    }

    @Test public void completedArchiveRetainsEveryRequiredEntry() throws Exception {
        File partial = completeArchive("complete.partial");
        File complete = LayerBackupManager.commitArchive(partial);
        assertFalse(partial.exists());
        try (ZipFile archive = new ZipFile(complete)) {
            assertEquals(4, archive.size());
        }
    }

    private File completeArchive(String name) throws IOException {
        File partial = temporaryFolder.newFile(name);
        try (ZipOutputStream output = new ZipOutputStream(new FileOutputStream(partial))) {
            for (String entry : new String[]{"manifest.json", "tables/features.json",
                    "tables/changes.json", "tables/attachments.json"}) {
                output.putNextEntry(new ZipEntry(entry));
                output.write("{}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
                output.closeEntry();
            }
        }
        return partial;
    }

    private File writeZip(File root, String name, int size) throws IOException {
        File file = new File(root, name);
        writeBytes(file, size);
        assertTrue(file.setLastModified(System.currentTimeMillis()));
        return file;
    }

    private void writeFile(File root, String name, int size) throws IOException {
        writeBytes(new File(root, name), size);
    }

    private void writeBytes(File file, int size) throws IOException {
        try (FileOutputStream out = new FileOutputStream(file)) {
            byte[] payload = new byte[size];
            Arrays.fill(payload, (byte) 7);
            out.write(payload);
        }
    }
}
