package com.nextgis.maplibui.service;

import org.junit.Test;
import static org.junit.Assert.*;

public class ForegroundFillPolicyTest {
    @Test public void permissionRefusalIsRecoverableWithoutTreatingEveryLifecycleErrorAsQuota() {
        assertEquals("permission", ForegroundFillPolicy.denial(new SecurityException()));
        assertNull(ForegroundFillPolicy.denial(new IllegalStateException(
                "Time limit already exhausted for foreground service type dataSync")));
        assertNull(ForegroundFillPolicy.denial(new IllegalArgumentException("notification")));
    }
}
