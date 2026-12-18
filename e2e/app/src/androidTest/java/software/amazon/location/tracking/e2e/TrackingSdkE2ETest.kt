// Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.amazon.location.tracking.e2e

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import software.amazon.location.auth.AuthHelper
import software.amazon.location.tracking.LocationTracker
import software.amazon.location.tracking.aws.LocationTrackingCallback
import software.amazon.location.tracking.database.LocationEntry

/**
 * E2E test for the tracking SDK against the live service, the way the README
 * uses it: sign in to the identity pool with the auth SDK, create a
 * LocationTracker for the test tracker, upload the device's location, and read
 * it back from the tracker.
 *
 * It runs on an emulator whose location scripts/run-e2e.sh sets to
 * EXPECTED_LATITUDE and EXPECTED_LONGITUDE, and reads its configuration from
 * instrumentation arguments.
 */
@RunWith(AndroidJUnit4::class)
class TrackingSdkE2ETest {
  // The test process has no activity on screen, so Android treats it as a
  // background app, which needs ACCESS_BACKGROUND_LOCATION to read locations.
  @get:Rule
  val locationPermission: GrantPermissionRule =
    GrantPermissionRule.grant(
      Manifest.permission.ACCESS_FINE_LOCATION,
      Manifest.permission.ACCESS_COARSE_LOCATION,
      Manifest.permission.ACCESS_BACKGROUND_LOCATION,
    )

  private val context = InstrumentationRegistry.getInstrumentation().targetContext

  private fun arg(name: String): String =
    InstrumentationRegistry.getArguments().getString(name)?.takeIf { it.isNotEmpty() }
      ?: throw IllegalStateException("$name instrumentation argument must be provided")

  /**
   * Waits for the GPS provider to report the location scripts/run-e2e.sh
   * feeds it, so the SDK reads a fix that has already arrived instead of
   * racing the first one.
   */
  @SuppressLint("MissingPermission")
  private suspend fun awaitGpsFix() {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    withTimeout(30_000) {
      while (locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER) == null) {
        delay(500)
      }
    }
  }

  @Test
  fun uploadsTheDeviceLocationAndReadsItBack() = runBlocking {
    val expectedLatitude = arg("EXPECTED_LATITUDE").toDouble()
    val expectedLongitude = arg("EXPECTED_LONGITUDE").toDouble()
    val credentials = AuthHelper.withCognitoIdentityPool(arg("IDENTITY_POOL_ID"), context)
    val tracker = LocationTracker(context, credentials, arg("TRACKER_NAME"))

    val uploaded = CompletableDeferred<List<LocationEntry>>()
    val callback = object : LocationTrackingCallback {
      override fun onLocationReceived(location: LocationEntry) {}
      override fun onUploadStarted(entries: List<LocationEntry>) {}
      override fun onUploaded(entries: List<LocationEntry>) {
        uploaded.complete(entries)
      }
      override fun onUploadSkipped(entries: LocationEntry) {}
      override fun onLocationAvailabilityChanged(locationAvailable: Boolean) {}
    }

    awaitGpsFix()
    val deviceLocation = tracker.getDeviceLocation(callback)
    assertNotNull("expected the emulator to report a device location", deviceLocation)
    withTimeout(60_000) { uploaded.await() }

    val trackerLocation = tracker.getTrackerDeviceLocation()
    assertNotNull("expected GetDevicePosition to return the uploaded position", trackerLocation)
    assertEquals("latitude", expectedLatitude, trackerLocation!!.latitude, 0.001)
    assertEquals("longitude", expectedLongitude, trackerLocation.longitude, 0.001)
  }
}
