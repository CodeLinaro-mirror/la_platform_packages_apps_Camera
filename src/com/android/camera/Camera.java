/*
 * Copyright (C) 2007 The Android Open Source Project
 * Copyright (c) 2009, Code Aurora Forum. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.camera;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.hardware.Camera.PictureCallback;
import android.hardware.Camera.Size;
import android.location.Location;
import android.location.LocationManager;
import android.location.LocationProvider;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Bundle;
import android.os.Debug;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import android.provider.MediaStore;
import android.os.StatFs;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.OrientationEventListener;
import android.view.SurfaceHolder;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.MenuItem.OnMenuItemClickListener;

import android.view.ViewGroup.LayoutParams;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.ZoomControls;
import android.view.View.OnClickListener;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.view.LayoutInflater;
import android.view.ViewConfiguration;
import android.view.MotionEvent;
import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;

import android.widget.ImageView;
import android.widget.Toast;
import android.widget.ZoomButtonsController;

import com.android.camera.gallery.Cancelable;
import com.android.camera.gallery.IImage;
import com.android.camera.gallery.IImageList;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;

import android.media.ExifInterface;
import java.util.HashMap;
import java.util.Date;

/**
 * Activity of the Camera which used to see preview and take pictures.
 */
public class Camera extends Activity implements View.OnClickListener,
        ShutterButton.OnShutterButtonListener, SurfaceHolder.Callback,
        Switcher.OnSwitchListener {

    private static final String TAG = "camera";

    private static final boolean DEBUG_TIME_OPERATIONS = false;

    private static final int CROP_MSG = 1;
    private static final int FIRST_TIME_INIT = 2;
    private static final int RESTART_PREVIEW = 3;
    private static final int CLEAR_SCREEN_DELAY = 4;

    private static final int SCREEN_DELAY = 2 * 60 * 1000;
    private static final int FOCUS_BEEP_VOLUME = 100;

    public static final int MENU_SWITCH_TO_VIDEO = 0;
    public static final int MENU_SWITCH_TO_CAMERA = 1;
    public static final int MENU_FLASH_SETTING = 2;
    public static final int MENU_FLASH_AUTO = 3;
    public static final int MENU_FLASH_ON = 4;
    public static final int MENU_FLASH_OFF = 5;
    public static final int MENU_SETTINGS = 6;
    public static final int MENU_GALLERY_PHOTOS = 7;
    public static final int MENU_GALLERY_VIDEOS = 8;
    public static final int MENU_SAVE_SELECT_PHOTOS = 30;
    public static final int MENU_SAVE_NEW_PHOTO = 31;
    public static final int MENU_SAVE_GALLERY_PHOTO = 34;
    public static final int MENU_SAVE_GALLERY_VIDEO_PHOTO = 35;
    public static final int MENU_SAVE_CAMERA_DONE = 36;
    public static final int MENU_SAVE_CAMERA_VIDEO_DONE = 37;

    private static final int NO_STORAGE_ERROR = -1;
    private static final int CANNOT_STAT_ERROR = -2;

    private static final float RAW_SNAPSHOT_SIZE = 6000000F;
    private static final float JPEG_SNAPSHOT_SIZE = 400000F;


    public static final String PARM_WHITE_BALANCE = "whitebalance";
    public static final String PARM_EFFECT = "effect";
    public static final String PARM_ISO = "iso";
    public static final String PARM_AUTOEXPOSURE = "exposure";
    public static final String PARM_LENSSHADING = "lensshading";
    public static final String PARM_AUTOFOCUS = "autofocus";
    public static final String PARM_ANTIBANDING = "antibanding";
    public static final String PARM_ZOOM = "zoom";
    public static final String PARM_PICTURE_FORMAT = "picture-format";
    public static final String PARM_LEDFLASH = "ledflash";

    private android.hardware.Camera.Parameters mParameters;

    // The parameter strings to communicate with camera driver.
    public static final String PARM_PICTURE_SIZE = "picture-size";
    public static final String PARM_JPEG_QUALITY = "jpeg-quality";
    public static final String PARM_ROTATION = "rotation";
    public static final String PARM_RECORD_LOCATION = "record-location";
    public static final String PARM_GPS_LATITUDE_REF = "gps-latitude-ref";
    public static final String PARM_GPS_LATITUDE = "gps-latitude";
    public static final String PARM_GPS_LONGITUDE_REF = "gps-longitude-ref";
    public static final String PARM_GPS_LONGITUDE = "gps-longitude";
    public static final String PARM_GPS_ALTITUDE_REF = "gps-altitude-ref";
    public static final String PARM_GPS_ALTITUDE = "gps-altitude";
    public static final String PARM_EXIF_DATETIME = "exif-dateTime";
    public static final String PARM_GPS_TIMESTAMP = "gps-timestamp";
    public static final String SUPPORTED_ZOOM = "zoom-values";
    public static final String SUPPORTED_EFFECT = "effect-values";
    public static final String SUPPORTED_ISO = "iso-values";
    public static final String SUPPORTED_AUTOEXPOSURE = "exposure-values";
    public static final String SUPPORTED_LENSSHADING = "lensshading-values";
    public static final String SUPPORTED_AUTOFOCUS = "autofocus-values";
    public static final String SUPPORTED_PICTURE_SIZE = "picture-size-values";
    public static final String SUPPORTED_PICTURE_FORMAT = "picture-format-values";
    public static final String SUPPORTED_LEDFLASH = "ledflash-values";

    private OrientationEventListener mOrientationListener;
    private int mLastOrientation = OrientationEventListener.ORIENTATION_UNKNOWN;
    private SharedPreferences mPreferences;

    private static String mPictureFormat;
    // This flag has a default value of true. It indicates that raw picture
    // data is not yet received. It is set to false in RawPictureCallback when
    // raw data is received & application is executing JpegPictureCallback.
    private boolean mRawWait = true;

    private static final int IDLE = 1;
    private static final int SNAPSHOT_IN_PROGRESS = 2;

    private static final int SNAPSHOT_COMPLETED = 3;

    private static final boolean SWITCH_CAMERA = true;
    private static final boolean SWITCH_VIDEO = false;

    private int mStatus = IDLE;
    private static final String sTempCropFilename = "crop-temp";

    private android.hardware.Camera mCameraDevice;
    private VideoPreview mSurfaceView;
    private SurfaceHolder mSurfaceHolder = null;
    private ShutterButton mShutterButton;
    private FocusRectangle mFocusRectangle;
    private ImageView mGpsIndicator;
    private ToneGenerator mFocusToneGenerator;
    private ZoomButtonsController mZoomButtons;
    private Switcher mSwitcher;

    // mPostCaptureAlert, mLastPictureButton, mThumbController
    // are non-null only if isImageCaptureIntent() is true.
    private ImageView mLastPictureButton;
    private ThumbnailController mThumbController;
    private boolean mKeepAndRestartPreview;
    private int mViewFinderWidth, mViewFinderHeight;
    private int mOriginalViewFinderWidth, mOriginalViewFinderHeight;
    private boolean mPreviewing = false;

    private Capturer mCaptureObject;
    private static final int MINIMUM_BRIGHTNESS = 0;
    private static final int MAXIMUM_BRIGHTNESS = 6;
    private int mbrightness = 3;
    private int mbrightness_step = 1;
    private ProgressBar brightnessProgressBar;

    private View mView;
    ZoomControls mZoomControls;
    private LayoutInflater mInflater;
    private static final long ZOOM_CONTROLS_TIMEOUT =
            ViewConfiguration.getZoomControlsTimeout();
    Runnable mZoomControlRunnable;

    private static int mZoom = 0;
    private int mCameraEnabled = 1;
    private ImageCapture mImageCapture = null;

    private int mSnapshotWidth, mSnapshotHeight;

    private boolean mPausing = false;
    private boolean mFirstTimeInitialized = false;
    private boolean mPendingFirstTimeInit = false;
    private static  int keypresscount = 0;
    private static  int keyup = 0;
    private boolean mFocusStatus = false;

    private boolean mIsImageCaptureIntent;
    private boolean mRecordLocation;

    private static final int FOCUS_NOT_STARTED = 0;
    private static final int FOCUSING = 1;
    private static final int FOCUSING_SNAP_ON_FINISH = 2;
    private static final int FOCUS_SUCCESS = 3;
    private static final int FOCUS_FAIL = 4;
    private int mFocusState = FOCUS_NOT_STARTED;

    private ContentResolver mContentResolver;
    private boolean mDidRegister = false;

    private final ArrayList<MenuItem> mGalleryItems = new ArrayList<MenuItem>();

    private LocationManager mLocationManager = null;

    // Use OneShotPreviewCallback to measure the time between
    // JpegPictureCallback and preview.
    private final OneShotPreviewCallback mOneShotPreviewCallback =
            new OneShotPreviewCallback();
    private final ShutterCallback mShutterCallback = new ShutterCallback();
    private final RawPictureCallback mRawPictureCallback =
            new RawPictureCallback();
    private final AutoFocusCallback mAutoFocusCallback =
            new AutoFocusCallback();
    // Use the ErrorCallback to capture the crash count
    // on the mediaserver
    private final ErrorCallback mErrorCallback = new ErrorCallback();

    private long mFocusStartTime;
    private long mFocusCallbackTime;
    private long mCaptureStartTime;
    private long mShutterCallbackTime;
    private long mRawPictureCallbackTime;
    private long mJpegPictureCallbackTime;
    private long mShutterdownTime;
    private long mShutterupTime;
    private int mPicturesRemaining;

    // These latency time are for the CameraLatency test.
    public long mAutoFocusTime;
    public long mShutterLag;
    public long mShutterAndRawPictureCallbackTime;
    public long mJpegPictureCallbackTimeLag;
    public long mRawPictureAndJpegPictureCallbackTime;

    //Add the media server tag
    public static boolean mMediaServerDied = false;
    // Focus mode. Options are pref_camera_focusmode_entryvalues.
    private String mFocusMode;

    private final Handler mHandler = new MainHandler();

    private static long mDateTaken = 0;

    private interface Capturer {
        Uri getLastCaptureUri();
        void onSnap();
    }

    /**
     * This Handler is used to post message back onto the main thread of the
     * application
     */
    private class MainHandler extends Handler {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case RESTART_PREVIEW: {
                    restartPreview();
                    break;
                }

                case CLEAR_SCREEN_DELAY: {
                    getWindow().clearFlags(
                            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    break;
                }

                case FIRST_TIME_INIT: {
                    initializeFirstTime();
                    break;
                }
            }
        }
    }

    // Snapshots can only be taken after this is called. It should be called
    // once only. We could have done these things in onCreate() but we want to
    // make preview screen appear as soon as possible.
    void initializeFirstTime() {
        if (mFirstTimeInitialized) return;

        // Create orientation listenter. This should be done first because it
        // takes some time to get first orientation.
        mOrientationListener =
                new OrientationEventListener(Camera.this) {
            @Override
            public void onOrientationChanged(int orientation) {
                // We keep the last known orientation. So if the user
                // first orient the camera then point the camera to
                // floor/sky, we still have the correct orientation.
                if (orientation != ORIENTATION_UNKNOWN) {
                    mLastOrientation = orientation;
                }
            }
        };
        mOrientationListener.enable();

        // Initialize location sevice.
        mLocationManager = (LocationManager)
                getSystemService(Context.LOCATION_SERVICE);
        readPreference();
        if (mRecordLocation) startReceivingLocationUpdates();

        checkStorage();

        // Initialize last picture button.
        mContentResolver = getContentResolver();
        if (!mIsImageCaptureIntent)  {
            findViewById(R.id.camera_switch).setOnClickListener(this);
            mLastPictureButton =
                    (ImageView) findViewById(R.id.review_thumbnail);
            mLastPictureButton.setOnClickListener(this);
            mThumbController = new ThumbnailController(
                    mLastPictureButton, mContentResolver);
            mThumbController.loadData(ImageManager.getLastImageThumbPath());
            // Update last image thumbnail.
            updateThumbnailButton();
        }

        // Initialize shutter button.
        mShutterButton = (ShutterButton) findViewById(R.id.shutter_button);
        mShutterButton.setOnShutterButtonListener(this);
        mShutterButton.setVisibility(View.VISIBLE);

        mFocusRectangle = (FocusRectangle) findViewById(R.id.focus_rectangle);
        updateFocusIndicator();

        // Initialize GPS indicator.
        mGpsIndicator = (ImageView) findViewById(R.id.gps_indicator);
        mGpsIndicator.setImageResource(R.drawable.ic_camera_sym_gps);

        ImageManager.ensureOSXCompatibleFolder();

        installIntentFilter();

        initializeFocusTone();

        // Disable zoom until driver is ready.
        // TODO: enable this.
        //initializeZoom();

        mFirstTimeInitialized = true;
    }

    private void updateThumbnailButton() {
        // Update last image if URI is invalid and the storage is ready.
        if (!mThumbController.isUriValid() && mPicturesRemaining >= 0) {
            updateLastImage();
        }
        mThumbController.updateDisplayIfNeeded();
    }

    // If the activity is paused and resumed, this method will be called in
    // onResume.
    void initializeSecondTime() {
        // Start orientation listener as soon as possible because it takes
        // some time to get first orientation.
        mOrientationListener.enable();

        // Start location update if needed.
        readPreference();
        if (mRecordLocation) startReceivingLocationUpdates();

        installIntentFilter();

        initializeFocusTone();

        checkStorage();

        if (!mIsImageCaptureIntent) {
            updateThumbnailButton();
        }
    }

    LocationListener [] mLocationListeners = new LocationListener[] {
            new LocationListener(LocationManager.GPS_PROVIDER),
            new LocationListener(LocationManager.NETWORK_PROVIDER)
    };

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals(Intent.ACTION_MEDIA_MOUNTED)
                    || action.equals(Intent.ACTION_MEDIA_UNMOUNTED)
                    || action.equals(Intent.ACTION_MEDIA_CHECKING)
                    || action.equals(Intent.ACTION_MEDIA_SCANNER_STARTED)) {
                checkStorage();
            } else if (action.equals(Intent.ACTION_MEDIA_SCANNER_FINISHED)) {
                checkStorage();
                if (!mIsImageCaptureIntent)  {
                    updateThumbnailButton();
                }
            }
        }
    };

    private class LocationListener
            implements android.location.LocationListener {
        Location mLastLocation;
        boolean mValid = false;
        String mProvider;

        public LocationListener(String provider) {
            mProvider = provider;
            mLastLocation = new Location(mProvider);
        }

        public void onLocationChanged(Location newLocation) {
            if (newLocation.getLatitude() == 0.0
                    && newLocation.getLongitude() == 0.0) {
                // Hack to filter out 0.0,0.0 locations
                return;
            }
            // If GPS is available before start camera, we won't get status
            // update so update GPS indicator when we receive data.
            if (mRecordLocation
                    && LocationManager.GPS_PROVIDER.equals(mProvider)) {
                mGpsIndicator.setVisibility(View.VISIBLE);
            }
            mLastLocation.set(newLocation);
            mValid = true;
        }

        public void onProviderEnabled(String provider) {
        }

        public void onProviderDisabled(String provider) {
            mValid = false;
        }

        public void onStatusChanged(
                String provider, int status, Bundle extras) {
            switch(status) {
                case LocationProvider.OUT_OF_SERVICE:
                case LocationProvider.TEMPORARILY_UNAVAILABLE: {
                    mValid = false;
                    if (mRecordLocation &&
                            LocationManager.GPS_PROVIDER.equals(provider)) {
                        mGpsIndicator.setVisibility(View.INVISIBLE);
                    }
                    break;
                }
            }
        }

        public Location current() {
            return mValid ? mLastLocation : null;
        }
    }

    private final class OneShotPreviewCallback
            implements android.hardware.Camera.PreviewCallback {
        public void onPreviewFrame(byte[] data,
                                   android.hardware.Camera camera) {
            long now = System.currentTimeMillis();
            if (mJpegPictureCallbackTime != 0) {
                mJpegPictureCallbackTimeLag = now - mJpegPictureCallbackTime;
                Log.v(TAG, "mJpegPictureCallbackTimeLag = "
                        + mJpegPictureCallbackTimeLag + "ms");
                mJpegPictureCallbackTime = 0;
            } else {
                Log.v(TAG, "Got first frame");
            }
            if (mShutterupTime != 0)
                Log.e(TAG,"<PROFILE> Shutter to Preview Latency = "
                        + (now - mShutterupTime) + " ms");
        }
    }

    private final class ShutterCallback
            implements android.hardware.Camera.ShutterCallback {
        public void onShutter() {
            mShutterCallbackTime = System.currentTimeMillis();
            mShutterLag = mShutterCallbackTime - mCaptureStartTime;
            Log.v(TAG, "mShutterLag = " + mShutterLag + "ms");
            clearFocusState();
        }
    }

    private final class RawPictureCallback implements PictureCallback {
        public void onPictureTaken(
                byte [] rawData, android.hardware.Camera camera) {
            mRawPictureCallbackTime = System.currentTimeMillis();
            mShutterAndRawPictureCallbackTime =
                mRawPictureCallbackTime - mShutterCallbackTime;
            Log.v(TAG, "mShutterAndRawPictureCallbackTime = "
                    + mShutterAndRawPictureCallbackTime + "ms");

            if (mShutterdownTime != 0)
                Log.e(TAG,"<PROFILE> Snapshot to Thumb Latency = "
                        + (mRawPictureCallbackTime - mShutterdownTime) + " ms");
            //This flag indicates that the RawPicture Callback is received by
            //the application and wait for Raw data is complete.
            mRawWait = false;

            if (mKeepAndRestartPreview) {
                mHandler.sendEmptyMessage(RESTART_PREVIEW);
            }
        }
    }

    private final class JpegPictureCallback implements PictureCallback {
        Location mLocation;

        public JpegPictureCallback(Location loc) {
            mLocation = loc;
        }

        public void onPictureTaken(
                final byte [] jpegData, final android.hardware.Camera camera) {
            if (mPausing) {
                return;
            }

            mJpegPictureCallbackTime = System.currentTimeMillis();
            mRawPictureAndJpegPictureCallbackTime =
                mJpegPictureCallbackTime - mRawPictureCallbackTime;
            Log.e(TAG, "<PROFILE> mRawPictureAndJpegPictureCallbackTime = "
                    + mRawPictureAndJpegPictureCallbackTime + " ms");

            if (mShutterdownTime != 0)
                Log.e(TAG,"<PROFILE> Snapshot to Snapshot Latency = "
                        + (mJpegPictureCallbackTime - mShutterdownTime) + " ms");

            if (jpegData != null) {
                mImageCapture.storeImage(jpegData, camera, mLocation);
            }
            // We send a restart preview request back to the handler although
            // it has been sent once from RawPictureCallback. This request
            // will update the mPictureRemaining before we start next
            // snapshot. It will not restart Preview if already previewing.

            mStatus = SNAPSHOT_COMPLETED;
            if (mKeepAndRestartPreview) {
                mHandler.sendEmptyMessage(RESTART_PREVIEW);
            }
            decrementkeypress();
        }
    };
    private void getDimensions(String pictureSize)
    {
            if (pictureSize.equals("5MP"))
            {
                 mSnapshotWidth = 2560;
                 mSnapshotHeight = 1920;
            }
            else if (pictureSize.equals("QXGA"))
            {
                 mSnapshotWidth = 2048;
                 mSnapshotHeight = 1536;
            }
            else if (pictureSize.equals("HD1080"))
            {
                 mSnapshotWidth = 1920;
                 mSnapshotHeight = 1080;
            }
            else if (pictureSize.equals("UXGA"))
            {
                 mSnapshotWidth = 1600;
                 mSnapshotHeight = 1200;
            }
            else if (pictureSize.equals("WXGA"))
            {
                 mSnapshotWidth = 1280;
                 mSnapshotHeight = 768;
            }
            else if (pictureSize.equals("HD720"))
            {
                 mSnapshotWidth = 1280;
                 mSnapshotHeight = 720;
            }
            else if (pictureSize.equals("XGA"))
            {
                 mSnapshotWidth = 1024;
                 mSnapshotHeight = 768;
            }
            else if (pictureSize.equals("SVGA"))
            {
                 mSnapshotWidth = 800;
                 mSnapshotHeight = 600;
            }
            else if (pictureSize.equals("WVGA"))
            {
                 mSnapshotWidth = 800;
                 mSnapshotHeight = 480;
            }
            else if (pictureSize.equals("VGA"))
            {
                 mSnapshotWidth = 640;
                 mSnapshotHeight = 480;
            }
            else if (pictureSize.equals("CIF"))
            {
                 mSnapshotWidth = 352;
                 mSnapshotHeight = 288;
            }
            else if (pictureSize.equals("QVGA"))
            {
                 mSnapshotWidth = 320;
                 mSnapshotHeight = 240;
            }
            else if (pictureSize.equals("QCIF"))
            {
                 mSnapshotWidth = 176;
                 mSnapshotHeight = 144;
            }
            else  // Default to XGA
            {
                 mSnapshotWidth = 1024;
                 mSnapshotHeight = 768;
            }
    }
     private OnSeekBarChangeListener mSeekListener = new OnSeekBarChangeListener() {
        public void onStartTrackingTouch(SeekBar bar) {
		// no support
        }
        public void onProgressChanged(SeekBar bar, int progress, boolean fromtouch) {
        }
        public void onStopTrackingTouch(SeekBar bar) {
        }
    };

    private final class AutoFocusCallback
            implements android.hardware.Camera.AutoFocusCallback {
        public void onAutoFocus(
                boolean focused, android.hardware.Camera camera) {
            mFocusCallbackTime = System.currentTimeMillis();
            mAutoFocusTime = mFocusCallbackTime - mFocusStartTime;
            Log.e(TAG, "<PROFILE> mAutoFocusTime = " + mAutoFocusTime + " ms");
            if (mFocusState == FOCUSING_SNAP_ON_FINISH) {
                // Take the picture no matter focus succeeds or fails. No need
                // to play the AF sound if we're about to play the shutter
                // sound.
                if (focused) {
                    mFocusState = FOCUS_SUCCESS;
                } else {
                    mFocusState = FOCUS_FAIL;
                }
                mImageCapture.onSnap();
            } else if (mFocusState == FOCUSING) {
                // User is half-pressing the focus key. Play the focus tone.
                // Do not take the picture now.
                ToneGenerator tg = mFocusToneGenerator;
                if (tg != null) {
                    tg.startTone(ToneGenerator.TONE_PROP_BEEP2);
                }
                if (focused) {
                    mFocusState = FOCUS_SUCCESS;
                } else {
                    mFocusState = FOCUS_FAIL;
                }
            } else if (mFocusState == FOCUS_NOT_STARTED) {
                // User has released the focus key before focus completes.
                // Do nothing.
            }
            updateFocusIndicator();
        }
    }

    private final class ErrorCallback
        implements android.hardware.Camera.ErrorCallback {
        public void  onError(int error, android.hardware.Camera camera) {
            if (error == android.hardware.Camera.CAMERA_ERROR_SERVER_DIED) {
                 mMediaServerDied = true;
                 Log.v(TAG, "media server died");
            }
        }
    }

    private class ImageCapture implements Capturer {

        private boolean mCancel = false;

        private Uri mLastContentUri;
        private Cancelable<Void> mAddImageCancelable;

        Bitmap mCaptureOnlyBitmap;

        private void storeImage(byte[] data, Location loc) {
            try {
                if( loc != null) {
                    mDateTaken = loc.getTime();
                } else {
                    mDateTaken = System.currentTimeMillis();
                }
                String ext = ".jpg";
                String store_location = "";
                String picture_format = mPreferences.getString(
                                                   CameraSettings.KEY_PICTURE_FORMAT,
                                                   getString(R.string.pref_camera_picture_format_default));
                if (picture_format.equals ("raw")) {
                    ext = ".raw";
                    loc = null;
                    store_location = ImageManager.CAMERA_RAW_IMAGE_BUCKET_NAME;
                }
                else
                    store_location = ImageManager.CAMERA_IMAGE_BUCKET_NAME;

                String name = createName(mDateTaken) + ext;
                mLastContentUri = ImageManager.addImage(
                        mContentResolver,
                        name,
                        mDateTaken,
                        loc, // location for the database goes here
                        0, // the dsp will use the right orientation so
                           // don't "double set it"
                        store_location,
                        name);
                if (mLastContentUri == null) {
                    // this means we got an error
                    mCancel = true;
                }
                if (!mCancel) {
                    mAddImageCancelable = ImageManager.storeImage(
                            mLastContentUri, mContentResolver,
                            0, null, data);
                    mAddImageCancelable.get();
                    mAddImageCancelable = null;
                    ImageManager.setImageSize(mContentResolver, mLastContentUri,
                            new File( store_location, name).length());
                }
            } catch (Exception ex) {
                Log.e(TAG, "Exception while compressing image.", ex);
            }
        }

        public void storeImage(final byte[] data,
                android.hardware.Camera camera, Location loc) {
            if (!mIsImageCaptureIntent) {
                storeImage(data, loc);
                sendBroadcast(new Intent(
                        "com.android.camera.NEW_PICTURE", mLastContentUri));
                setLastPictureThumb(data, mImageCapture.getLastCaptureUri());
                mThumbController.updateDisplayIfNeeded();
            } else {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = 4;
                mCaptureOnlyBitmap = BitmapFactory.decodeByteArray(
                        data, 0, data.length, options);
                showPostCaptureAlert();
            }
        }

        /**
         * Initiate the capture of an image.
         */
        public void initiate() {
            if (mCameraDevice == null) {
                return;
            }

            mCancel = false;

            capture();
        }

        public Uri getLastCaptureUri() {
            return mLastContentUri;
        }

        public Bitmap getLastBitmap() {
            return mCaptureOnlyBitmap;
        }

        private void capture() {
            mCaptureOnlyBitmap = null;

            int orientation = mLastOrientation;
            if (orientation != OrientationEventListener.ORIENTATION_UNKNOWN) {
                orientation += 90;
            }
            orientation = ImageManager.roundOrientation(orientation);
            Log.v(TAG, "mLastOrientation = " + mLastOrientation
                    + ", orientation = " + orientation);

            mParameters.set(PARM_ROTATION, orientation);

            Boolean recordLocation = mPreferences.getBoolean("pref_camera_recordlocation_key", false);
            // store GPS information for only jpeg pictures
            String picture_format = mPreferences.getString(
                                      CameraSettings.KEY_PICTURE_FORMAT,
                       getString(R.string.pref_camera_picture_format_default));
            if ( (!(picture_format.equals ("raw"))) && (recordLocation) ) {
                mParameters.set(PARM_RECORD_LOCATION, "1");
            }

            Location loc = recordLocation ? getCurrentLocation() : null;

            // Quality 75 has visible artifacts, and quality 90 looks great but the files begin to
            // get large. 85 is a good compromise between the two.
	        String jpegQuality = mPreferences.getString(CameraSettings.KEY_JPEG_QUALITY, CameraSettings.DEFAULT_JPEG_QUALITY_VALUE);
		    int index = jpegQuality.indexOf('_',0);
		    if (index != -1) {
		         jpegQuality = jpegQuality.substring(0,index);
	        }
            mParameters.set("jpeg-quality",  Integer.parseInt(jpegQuality));

            String picture_size = mPreferences.getString(CameraSettings.KEY_PICTURE_SIZE, CameraSettings.DEFAULT_PICTURE_SIZE_VALUE);
            getDimensions(picture_size);
            Log.i(TAG, "Snapshot Width x Height = " + mSnapshotWidth +"x"+ mSnapshotHeight);
            mParameters.setPictureSize(mSnapshotWidth, mSnapshotHeight);

            if (loc != null) {
                double lat = loc.getLatitude();
                double lon = loc.getLongitude();
                boolean hasLatLon = (lat != 0.0d) || (lon != 0.0d);
                Log.v(TAG, "in capture lat = " + lat + " lon = " + lon);

                if (hasLatLon)
                {
                    String latRef= "N";
                    String lonRef= "E";
                    if(lat < 0) {
                        latRef = "S";
                        lat *= -1;
                    }
                    if (lon < 0) {
                        lonRef = "W";
                        lon *= -1;
                    }
                    String latRefString = String.valueOf(latRef);
                    mParameters.set(PARM_GPS_LATITUDE_REF,  latRefString);

                    String latString = String.valueOf(lat);
                    mParameters.set(PARM_GPS_LATITUDE,  latString);

                    String lonRefString = String.valueOf(lonRef);
                    mParameters.set(PARM_GPS_LONGITUDE_REF,  lonRefString);

                    String lonString = String.valueOf(lon);
                    mParameters.set(PARM_GPS_LONGITUDE, lonString);
                    if (loc.hasAltitude()) {
                        Double altitude = loc.getAltitude();
                        Double altitudeX1000 = altitude * 1000;
                        long altitudeDividend = altitudeX1000.longValue();
                        if(altitudeDividend < 0) {
                            altitudeDividend *= -1;
                            mParameters.set(PARM_GPS_ALTITUDE_REF,  1);
                        }
                        else
                            mParameters.set(PARM_GPS_ALTITUDE_REF,  0);
                        Log.v(TAG, "has altitude :" + altitude.toString());
                        String altString = String.valueOf(altitudeDividend);
                        mParameters.set(PARM_GPS_ALTITUDE,  altString);
                    }
                }
            }
            mDateTaken = System.currentTimeMillis();
            if (mDateTaken != 0) {
                String datetime = DateFormat.format("yyyy:MM:dd kk:mm:ss", mDateTaken).toString();
                Log.v(TAG,"datetime : " +  datetime);
                mParameters.set(PARM_EXIF_DATETIME,  datetime);
            }

            Size pictureSize = mParameters.getPictureSize();
            // resize the SurfaceView to the aspect-ratio of the still image
            // and so that we can see the full image that was taken
            // As the aspect ratio of the picture size dimensions is not the
            // same with the aspect ratio of the preview size, setting this
            // aspect ratio will result in displaying the immediate preview
            // after snapshot as chopped.
            // mSurfaceView.setAspectRatio(pictureSize.width, pictureSize.height);

            mCameraDevice.setParameters(mParameters);

            incrementkeypress();
            try {
                mCameraDevice.takePicture(mShutterCallback, mRawPictureCallback,
                    new JpegPictureCallback(loc));
            } catch(RuntimeException ex) {
                Log.e(TAG, "takePicture failed ");

                /* Call decrementkeypress to allow processing of next keypress */
                decrementkeypress();

                /* Restart preview to make sure that preview is restarted
                 * in case the exception was generated after the lower layers
                 * stopped the preview. Even otherwise, just restart preview
                 * to be safe. */
                mHandler.sendEmptyMessage(RESTART_PREVIEW);
            }
            mPreviewing = false;
        }

        public void onSnap() {
            // If we are already in the middle of taking a snapshot then ignore.
            if (mPausing || mStatus == SNAPSHOT_IN_PROGRESS || !mPreviewing) {
                return;
            }
            mCaptureStartTime = System.currentTimeMillis();

            // Don't check the filesystem here, we can't afford the latency.
            // Instead, check the cached value which was calculated when the
            // preview was restarted.
            if (mPicturesRemaining < 1) {
                updateStorageHint(mPicturesRemaining);
                return;
            }

            mStatus = SNAPSHOT_IN_PROGRESS;

            mKeepAndRestartPreview = true;

            mImageCapture.initiate();
        }

        private void clearLastBitmap() {
            if (mCaptureOnlyBitmap != null) {
                mCaptureOnlyBitmap.recycle();
                mCaptureOnlyBitmap = null;
            }
        }
    }

    private void setLastPictureThumb(byte[] data, Uri uri) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 16;
        Bitmap lastPictureThumb =
                BitmapFactory.decodeByteArray(data, 0, data.length, options);
        mThumbController.setData(uri, lastPictureThumb);
    }

    private static String createName(long dateTaken) {
        return DateFormat.format("yyyy-MM-dd kk.mm.ss", dateTaken).toString();
    }

    @Override
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);

        if(CameraHolder.instance().getIsCameraRelease() == true) {
            Log.v(TAG, "OnCreate call while switching");
            CameraHolder.instance().setIsCameraRelease();
        } else {
            Log.v(TAG, "OnCreate call for Camera Launch, and not while switching, reset the mZoom");
            mZoom = 0;
        }

        Window win = getWindow();
        win.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.camera);
        mSurfaceView = (VideoPreview) findViewById(R.id.camera_preview);
        mViewFinderWidth = mSurfaceView.getLayoutParams().width;
        mViewFinderHeight = mSurfaceView.getLayoutParams().height;
        mPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        mPictureFormat = mPreferences.getString(CameraSettings.KEY_PICTURE_FORMAT,
                          getString(R.string.pref_camera_picture_format_default));
        mRawWait = true;

        mShutterdownTime = 0;
        mShutterupTime = 0;

        /*
         * To reduce startup time, we start the preview in another thread.
         * We make sure the preview is started at the end of onCreate.
         */
        Thread startPreviewThread = new Thread(new Runnable() {
            public void run() {
                startPreview();
            }
        });
        startPreviewThread.start();

        mGpsIndicator = (ImageView) findViewById(R.id.gps_indicator);
        mSurfaceView.setAspectRatio(VideoPreview.DONT_CARE);

        // don't set mSurfaceHolder here. We have it set ONLY within
        // surfaceChanged / surfaceDestroyed, other parts of the code
        // assume that when it is set, the surface is also set.
        SurfaceHolder holder = mSurfaceView.getHolder();
        holder.addCallback(this);
        holder.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);

        mIsImageCaptureIntent = isImageCaptureIntent();
        LayoutInflater inflater = getLayoutInflater();

        ViewGroup rootView = (ViewGroup) findViewById(R.id.camera);
        if (mIsImageCaptureIntent) {
            View controlBar = inflater.inflate(
                    R.layout.attach_camera_control, rootView);
            controlBar.findViewById(R.id.btn_cancel).setOnClickListener(this);
            controlBar.findViewById(R.id.btn_retake).setOnClickListener(this);
            controlBar.findViewById(R.id.btn_done).setOnClickListener(this);
        } else {
            inflater.inflate(R.layout.camera_control, rootView);
            mSwitcher = ((Switcher) findViewById(R.id.camera_switch));
            mSwitcher.setOnSwitchListener(this);
            mSwitcher.addTouchView(findViewById(R.id.camera_switch_set));
        }

        mShutterButton = (ShutterButton) findViewById(R.id.shutter_button);
        mShutterButton.setOnShutterButtonListener(this);
        mShutterButton.setVisibility(View.VISIBLE);

        brightnessProgressBar = (ProgressBar) findViewById(R.id.progress);
        if (brightnessProgressBar instanceof SeekBar) {
            SeekBar seeker = (SeekBar) brightnessProgressBar;
            seeker.setOnSeekBarChangeListener(mSeekListener);
        }
        brightnessProgressBar.setMax(MAXIMUM_BRIGHTNESS);
        brightnessProgressBar.setProgress(mbrightness);
        View zoomControls = createZoomControls();
        RelativeLayout root = (RelativeLayout) findViewById(R.id.camera);
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
        LayoutParams.WRAP_CONTENT,
        LayoutParams.WRAP_CONTENT);
        params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        params.addRule(RelativeLayout.CENTER_HORIZONTAL);
        root.addView(zoomControls, params);

        // Make sure the services are loaded.
        try {
            startPreviewThread.join();
        } catch (InterruptedException ex) {
            // ignore
        }

        ImageManager.ensureOSXCompatibleFolder();
    }

    @Override
    public void onStart() {
        super.onStart();
        mRawWait = true;
        if (!mIsImageCaptureIntent) {
            mSwitcher.setSwitch(SWITCH_CAMERA);
        }
        mPictureFormat = mPreferences.getString(CameraSettings.KEY_PICTURE_FORMAT,
                          getString(R.string.pref_camera_picture_format_default));
    }

    private void checkStorage() {
        if (ImageManager.isMediaScannerScanning(getContentResolver())) {
            mPicturesRemaining = MenuHelper.NO_STORAGE_ERROR;
        } else {
            calculatePicturesRemaining();
        }
        updateStorageHint(mPicturesRemaining);
    }

    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_retake:
                hidePostCaptureAlert();
                restartPreview();
                break;
            case R.id.review_thumbnail:
                if (isCameraIdle()) {
                    viewLastImage();
                }
                break;
            case R.id.btn_done:
                doAttach();
                break;
            case R.id.btn_cancel:
                doCancel();
        }
    }

    private void doAttach() {
        if (mPausing) {
            return;
        }
        Bitmap bitmap = mImageCapture.getLastBitmap();

        String cropValue = null;
        Uri saveUri = null;

        Bundle myExtras = getIntent().getExtras();
        if (myExtras != null) {
            saveUri = (Uri) myExtras.getParcelable(MediaStore.EXTRA_OUTPUT);
            cropValue = myExtras.getString("crop");
        }


        if (cropValue == null) {
            // First handle the no crop case -- just return the value.  If the
            // caller specifies a "save uri" then write the data to it's
            // stream. Otherwise, pass back a scaled down version of the bitmap
            // directly in the extras.
            if (saveUri != null) {
                OutputStream outputStream = null;
                try {
                    outputStream = mContentResolver.openOutputStream(saveUri);
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 75,
                            outputStream);
                    outputStream.close();

                    setResult(RESULT_OK);
                    finish();
                } catch (IOException ex) {
                    // ignore exception
                } finally {
                    if (outputStream != null) {
                        try {
                            outputStream.close();
                        } catch (IOException ex) {
                            // ignore exception
                        }
                    }
                }
            } else {
                float scale = .5F;
                Matrix m = new Matrix();
                m.setScale(scale, scale);

                bitmap = Bitmap.createBitmap(bitmap, 0, 0,
                        bitmap.getWidth(),
                        bitmap.getHeight(),
                        m, true);

                setResult(RESULT_OK,
                        new Intent("inline-data").putExtra("data", bitmap));
                finish();
            }
        } else {
            // Save the image to a temp file and invoke the cropper
            Uri tempUri = null;
            FileOutputStream tempStream = null;
            try {
                File path = getFileStreamPath(sTempCropFilename);
                path.delete();
                tempStream = openFileOutput(sTempCropFilename, 0);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 75, tempStream);
                tempStream.close();
                tempUri = Uri.fromFile(path);
            } catch (FileNotFoundException ex) {
                setResult(Activity.RESULT_CANCELED);
                finish();
                return;
            } catch (IOException ex) {
                setResult(Activity.RESULT_CANCELED);
                finish();
                return;
            } finally {
                if (tempStream != null) {
                    try {
                        tempStream.close();
                    } catch (IOException ex) {
                        // ignore exception
                    }
                }
            }

            Bundle newExtras = new Bundle();
            if (cropValue.equals("circle")) {
                newExtras.putString("circleCrop", "true");
            }
            if (saveUri != null) {
                newExtras.putParcelable(MediaStore.EXTRA_OUTPUT, saveUri);
            } else {
                newExtras.putBoolean("return-data", true);
            }

            Intent cropIntent = new Intent();
            cropIntent.setClass(Camera.this, CropImage.class);
            cropIntent.setData(tempUri);
            cropIntent.putExtras(newExtras);

            startActivityForResult(cropIntent, CROP_MSG);
        }
    }

    private void doCancel() {
        setResult(RESULT_CANCELED, new Intent());
        finish();
    }

    private synchronized void incrementkeypress() {
               keypresscount++;
         }

    private synchronized void decrementkeypress() {
        if(keypresscount > 0)
            keypresscount--;
    }
    private synchronized int keypressvalue() {
               return keypresscount;
                               }


    public void onShutterButtonFocus(ShutterButton button, boolean pressed) {
        if (mPausing) {
            return;
        }
        mFocusStatus = true;
        int keydown =  keypressvalue();
        if(keydown==0 && pressed)
         {
            keyup = 1;
            Log.v(TAG, "the keydown is  pressed first time");
            mShutterdownTime = System.currentTimeMillis();
         }
        else if(keydown!=0 && pressed)
         {
            Log.v(TAG, "the keydown is pressed next time ");
            mFocusStatus = false;
            return;
         }
         else if(keyup==0 && !pressed)
         {
           Log.v(TAG, "the keyup is pressed second time ");
           mFocusStatus = false;
           return;
         }
         else if(keyup==1 && !pressed)
         {
          Log.v(TAG, "the keyup is pressed first time ");
          keyup = 0;
         }
        switch (button.getId()) {
            case R.id.shutter_button:
                if(mFirstTimeInitialized)
                   doFocus(pressed);
                break;
        }
    }

    public void onShutterButtonClick(ShutterButton button) {
        mShutterupTime = System.currentTimeMillis();
        if (mPausing) {
            return;
        }

        if(!mFocusStatus)
        {
           return;
        }

        if (mStatus != IDLE)
        {
           return;
        }

        switch (button.getId()) {
            case R.id.shutter_button:
                if(mFirstTimeInitialized)
                   doSnap();
                break;
        }
    }

    private void updateStorageHint() {
        updateStorageHint(calculateRemaining());
    }

    private OnScreenHint mStorageHint;

    private void updateStorageHint(int remaining) {
        String noStorageText = null;

        if (remaining == MenuHelper.NO_STORAGE_ERROR) {
            String state = Environment.getExternalStorageState();
            if (state == Environment.MEDIA_CHECKING ||
                    ImageManager.isMediaScannerScanning(getContentResolver())) {
                noStorageText = getString(R.string.preparing_sd);
            } else {
                noStorageText = getString(R.string.no_storage);
            }
        } else if (remaining < 1) {
            noStorageText = getString(R.string.not_enough_space);
        }

        if (noStorageText != null) {
            if (mStorageHint == null) {
                mStorageHint = OnScreenHint.makeText(this, noStorageText);
            } else {
                mStorageHint.setText(noStorageText);
            }
            mStorageHint.show();
        } else if (mStorageHint != null) {
            mStorageHint.cancel();
            mStorageHint = null;
        }
    }

    void installIntentFilter() {
        // install an intent filter to receive SD card related events.
        IntentFilter intentFilter =
                new IntentFilter(Intent.ACTION_MEDIA_MOUNTED);
        intentFilter.addAction(Intent.ACTION_MEDIA_UNMOUNTED);
        intentFilter.addAction(Intent.ACTION_MEDIA_SCANNER_STARTED);
        intentFilter.addAction(Intent.ACTION_MEDIA_SCANNER_FINISHED);
        intentFilter.addAction(Intent.ACTION_MEDIA_CHECKING);
        intentFilter.addDataScheme("file");
        registerReceiver(mReceiver, intentFilter);
        mDidRegister = true;
    }

    void initializeFocusTone() {
        // Initialize focus tone generator.
        try {
            mFocusToneGenerator = new ToneGenerator(
                    AudioManager.STREAM_SYSTEM, FOCUS_BEEP_VOLUME);
        } catch (Throwable ex) {
            Log.w(TAG, "Exception caught while creating tone generator: ", ex);
            mFocusToneGenerator = null;
        }
    }

    void readPreference() {
        mRecordLocation = mPreferences.getBoolean(
                "pref_camera_recordlocation_key", false);
        mFocusMode = mPreferences.getString(
                CameraSettings.KEY_FOCUS_MODE,
                getString(R.string.pref_camera_focusmode_default));
    }

    @Override
    public void onResume() {
        super.onResume();

        mPausing = false;
        mJpegPictureCallbackTime = 0;
        mImageCapture = new ImageCapture();
        mRawWait = true;
        // Start the preview if it is not started.
        if (!mPreviewing) {
            startPreview();
        }

        if (mSurfaceHolder != null) {
            // If first time initialization is not finished, put it in the
            // message queue.
            if (!mFirstTimeInitialized) {
                mHandler.sendEmptyMessage(FIRST_TIME_INIT);
            } else {
                initializeSecondTime();
            }
        }

        mHandler.sendEmptyMessageDelayed(CLEAR_SCREEN_DELAY, SCREEN_DELAY);
    }


    private static ImageManager.DataLocation dataLocation() {
        return ImageManager.DataLocation.EXTERNAL;
    }

    @Override
    protected void onPause() {
        //set the camera switch flag, whose information will be used in
        //onCreate function, to determine whether to reset the mZoom value or not.
        CameraHolder.instance().setIsCameraRelease();
        mPausing = true;
        stopPreview();
        // Close the camera now because other activities may need to use it.
        closeCamera();

        if (mFirstTimeInitialized) {
            mOrientationListener.disable();
            mGpsIndicator.setVisibility(View.INVISIBLE);
            if (!mIsImageCaptureIntent) {
                mThumbController.storeData(
                        ImageManager.getLastImageThumbPath());
            }
            hidePostCaptureAlert();
        }
        keypresscount = 0;
        if (mDidRegister) {
            unregisterReceiver(mReceiver);
            mDidRegister = false;
        }
        stopReceivingLocationUpdates();

        if (mFocusToneGenerator != null) {
            mFocusToneGenerator.release();
            mFocusToneGenerator = null;
        }

        if (mStorageHint != null) {
            mStorageHint.cancel();
            mStorageHint = null;
        }

        // If we are in an image capture intent and has taken
        // a picture, we just clear it in onPause.
        mImageCapture.clearLastBitmap();
        mImageCapture = null;

        // This is necessary to make the ZoomButtonsController unregister
        // its configuration change receiver.
        if (mZoomButtons != null) {
            mZoomButtons.setVisible(false);
        }

        // Remove the messages in the event queue.
        mHandler.removeMessages(CLEAR_SCREEN_DELAY);
        mHandler.removeMessages(RESTART_PREVIEW);
        mHandler.removeMessages(FIRST_TIME_INIT);

        super.onPause();
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case CROP_MSG: {
                Intent intent = new Intent();
                if (data != null) {
                    Bundle extras = data.getExtras();
                    if (extras != null) {
                        intent.putExtras(extras);
                    }
                }
                setResult(resultCode, intent);
                finish();

                File path = getFileStreamPath(sTempCropFilename);
                path.delete();

                break;
            }
        }
    }

    private boolean canTakePicture() {
        return isCameraIdle() && mPreviewing && (mPicturesRemaining > 0);
    }

    private void autoFocus() {
        // Initiate autofocus only when preview is started and snapshot is not
        // in progress.
        if (canTakePicture()) {
            Log.v(TAG, "Start autofocus.");
            if (mZoomButtons != null) mZoomButtons.setVisible(false);
            mFocusStartTime = System.currentTimeMillis();
            mFocusState = FOCUSING;
            updateFocusIndicator();

            // Set Auto focus parameter.
            String autofocus = mPreferences.getString(CameraSettings.KEY_AUTOFOCUS,
                                            getString(R.string.pref_camera_autofocus_default));
            mParameters.set(PARM_AUTOFOCUS, autofocus);
            mCameraDevice.setParameters(mParameters);

            mCameraDevice.autoFocus(mAutoFocusCallback);
        }
        else if(mPicturesRemaining < 1) {
            updateStorageHint(mPicturesRemaining);
        }
    }

    private void clearFocusState() {
        mFocusState = FOCUS_NOT_STARTED;
        updateFocusIndicator();
    }

    private void updateFocusIndicator() {
        if (mFocusRectangle == null) return;

        if (mFocusState == FOCUSING || mFocusState == FOCUSING_SNAP_ON_FINISH) {
            mFocusRectangle.showStart();
        } else if (mFocusState == FOCUS_SUCCESS) {
            mFocusRectangle.showSuccess();
        } else if (mFocusState == FOCUS_FAIL) {
            mFocusRectangle.showFail();
        } else {
            mFocusRectangle.clear();
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        mHandler.sendEmptyMessageDelayed(CLEAR_SCREEN_DELAY, SCREEN_DELAY);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        switch (keyCode) {
            case KeyEvent.KEYCODE_BACK:
                if (!isCameraIdle()) {
                    // ignore backs while we're taking a picture
                    return true;
                }
                break;
        case KeyEvent.KEYCODE_FOCUS:
            if (event.getRepeatCount() == 0) {
                doFocus(true);
            }
            return true;
        case KeyEvent.KEYCODE_CAMERA:
            if (event.getRepeatCount() == 0) {
                doSnap();
            }
            return true;
        case KeyEvent.KEYCODE_DPAD_LEFT:
            if ( (mPreviewing) &&
                 (mFocusState != FOCUSING) &&
                 (mFocusState != FOCUSING_SNAP_ON_FINISH) ) {
                if (mbrightness > MINIMUM_BRIGHTNESS) {
                    mbrightness-=mbrightness_step;

                    /* Set the "luma-adaptation" parameter */
                    mParameters = mCameraDevice.getParameters();
                    mParameters.set("luma-adaptation", String.valueOf(mbrightness));
                    mCameraDevice.setParameters(mParameters);
                }

                brightnessProgressBar.setProgress(mbrightness);
                brightnessProgressBar.setVisibility(View.VISIBLE);

            }
            break;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                if ( (mPreviewing) &&
                     (mFocusState != FOCUSING) &&
                     (mFocusState != FOCUSING_SNAP_ON_FINISH) ) {
                    if (mbrightness < MAXIMUM_BRIGHTNESS) {
                        mbrightness+=mbrightness_step;

                        /* Set the "luma-adaptation" parameter */
                        mParameters = mCameraDevice.getParameters();
                        mParameters.set("luma-adaptation", String.valueOf(mbrightness));
                        mCameraDevice.setParameters(mParameters);
                }

                    brightnessProgressBar.setProgress(mbrightness);
                    brightnessProgressBar.setVisibility(View.VISIBLE);

                }
                break;

            case KeyEvent.KEYCODE_DPAD_CENTER:
                // If we get a dpad center event without any focused view, move
                // the focus to the shutter button and press it.
                if (event.getRepeatCount() == 0) {
                    // Start auto-focus immediately to reduce shutter lag. After
                    // the shutter button gets the focus, doFocus() will be
                    // called again but it is fine.
                    doFocus(true);
                    if (mShutterButton.isInTouchMode()) {
                        mShutterButton.requestFocusFromTouch();
                    } else {
                        mShutterButton.requestFocus();
                    }
                    mShutterButton.setPressed(true);
                }
                return true;
            }

            return super.onKeyDown(keyCode, event);
        }

    @Override
        public boolean onKeyUp(int keyCode, KeyEvent event) {
        switch (keyCode) {
        case KeyEvent.KEYCODE_FOCUS:
            doFocus(false);
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

/*    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                // Show zoom buttons only when preview is started and snapshot
                // is not in progress. mZoomButtons may be null if it is not
                // initialized.
                if (!mPausing && isCameraIdle() && mPreviewing
                        && mZoomButtons != null) {
                    mZoomButtons.setVisible(true);
                }
                return true;
        }
        return super.onTouchEvent(event);
    } */

    private void doSnap() {
        // If the user has half-pressed the shutter and focus is completed, we
        // can take the photo right away. If the focus mode is infinity, we can
        // also take the photo.
        String focusmode = mPreferences.getString(CameraSettings.KEY_FOCUS_MODE,
                                                                     CameraSettings.DEFAULT_FOCUS_MODE);
        if (focusmode.equals("infinity")
                || (mFocusState == FOCUS_SUCCESS
                || mFocusState == FOCUS_FAIL)) {
            if (mZoomButtons != null) mZoomButtons.setVisible(false);
            mImageCapture.onSnap();
        } else if (mFocusState == FOCUSING) {
            // Half pressing the shutter (i.e. the focus button event) will
            // already have requested AF for us, so just request capture on
            // focus here.
            mFocusState = FOCUSING_SNAP_ON_FINISH;
        } else if (mFocusState == FOCUS_NOT_STARTED) {
            // Focus key down event is dropped for some reasons. Just ignore.
        }
    }

    private void doFocus(boolean pressed) {
        // Do the focus if the mode is auto. No focus needed in infinity mode.
        String focusmode = mPreferences.getString(CameraSettings.KEY_FOCUS_MODE,
                                                                      CameraSettings.DEFAULT_FOCUS_MODE);
        if (focusmode.equals("auto")) {
            if (pressed) {  // Focus key down.
                autoFocus();
            } else {  // Focus key up.
                if (mFocusState != FOCUSING_SNAP_ON_FINISH) {
                    // User releases half-pressed focus key.
                    clearFocusState();
                }
            }
        }
    }

    public void surfaceChanged(SurfaceHolder holder, int format, int w, int h) {
        // Make sure we have a surface in the holder before proceeding.
        if (holder.getSurface() == null) {
            Log.d(TAG, "holder.getSurface() == null");
            return;
        }

        mSurfaceHolder = holder;
        mViewFinderWidth = w;
        mViewFinderHeight = h;

        // Sometimes surfaceChanged is called after onPause. Ignore it.
        if (mPausing) return;

        // Set preview display if the surface is being created. Preview was
        // already started.
        if (holder.isCreating()) {
            setPreviewDisplay(holder);
        }

        // If first time initialization is not finished, send a message to do
        // it later. We want to finish surfaceChanged as soon as possible to let
        // user see preview first.
        if (!mFirstTimeInitialized) {
            mHandler.sendEmptyMessage(FIRST_TIME_INIT);
        } else {
            initializeSecondTime();
        }
    }

    public void surfaceCreated(SurfaceHolder holder) {
    }

    public void surfaceDestroyed(SurfaceHolder holder) {
        stopPreview();
        mSurfaceHolder = null;
    }

    private void closeCamera() {
        if (mCameraDevice != null) {
            CameraHolder.instance().release();
            mCameraDevice = null;
            mPreviewing = false;
        }
    }

    private boolean ensureCameraDevice() {
        if (mCameraDevice == null) {
            try {
                mCameraDevice = CameraHolder.instance().open();
            } catch (RuntimeException e) {
                Log.e(TAG, "Failed to open Camera Device");
                return false;
            }
        }
        return mCameraDevice != null;
    }

    private void updateLastImage() {
        IImageList list = ImageManager.allImages(
            mContentResolver,
            dataLocation(),
            ImageManager.INCLUDE_IMAGES,
            ImageManager.SORT_ASCENDING,
            ImageManager.CAMERA_IMAGE_BUCKET_ID);
        int count = list.getCount();
        if (count > 0) {
            IImage image = list.getImageAt(count - 1);
            Uri uri = image.fullSizeImageUri();
            mThumbController.setData(uri, image.miniThumbBitmap());
        } else {
            mThumbController.setData(null, null);
        }
        list.deactivate();
    }

    private void restartPreview() {
        // make sure the surfaceview fills the whole screen when previewing
        mSurfaceView.setAspectRatio(VideoPreview.DONT_CARE);
        startPreview();

        // Calculate this in advance of each shot so we don't add to shutter
        // latency. It's true that someone else could write to the SD card in
        // the mean time and fill it, but that could have happened between the
        // shutter press and saving the JPEG too.

        if(!(mStatus == SNAPSHOT_IN_PROGRESS && mRawWait == false))
            calculatePicturesRemaining();
    }

    private void setPreviewDisplay(SurfaceHolder holder) {
        try {
            if (!ensureCameraDevice()) {
                Log.e(TAG, "setPreviewDisplay: No camera device found ");
                return;
            }
            mCameraDevice.setPreviewDisplay(holder);
        } catch (Throwable ex) {
            closeCamera();
            throw new RuntimeException("setPreviewDisplay failed", ex);
        }
    }

    private void startPreview() {
        if (mPausing) return;

        if (!ensureCameraDevice()) {
            Log.e(TAG, "startPreview: No camera device found ");
            return;
        }

        if (isFinishing()) return;

        // If we get the restart preview request from JPEG Callback after
        // store to sdcard operation is complete, we set the state to idle and
        // if already previewing we return back from here.
        if(mStatus == SNAPSHOT_COMPLETED && mRawWait == false) {
            mStatus = IDLE;
            mRawWait = true;
            if(mPreviewing)
                return;
        }

        // If we're previewing already, stop the preview first (this will
        // blank the screen).
        if (mPreviewing) stopPreview();
        setPreviewDisplay(mSurfaceHolder);

        setCameraParameter();

        final long wallTimeStart = SystemClock.elapsedRealtime();
        final long threadTimeStart = Debug.threadCpuTimeNanos();

        // Set one shot preview callback for latency measurement.
        mCameraDevice.setOneShotPreviewCallback(mOneShotPreviewCallback);
        mCameraDevice.setErrorCallback(mErrorCallback);
        try {
            Log.v(TAG, "startPreview");
            mCameraDevice.startPreview();
        } catch (Throwable ex) {
            closeCamera();
            throw new RuntimeException("startPreview failed", ex);
        }
        mPreviewing = true;
        if(!(mStatus == SNAPSHOT_IN_PROGRESS && mRawWait == false))
            mStatus = IDLE;

        long threadTimeEnd = Debug.threadCpuTimeNanos();
        long wallTimeEnd = SystemClock.elapsedRealtime();
        if ((wallTimeEnd - wallTimeStart) > 3000) {
            Log.w(TAG, "startPreview() to " + (wallTimeEnd - wallTimeStart)
                    + " ms. Thread time was"
                    + (threadTimeEnd - threadTimeStart) / 1000000 + " ms.");
        }
    }

    private void stopPreview() {
        if (mCameraDevice != null && mPreviewing) {
            Log.v(TAG, "stopPreview");
            //mCameraEnabled should be set to zero to disable the zoom
            //settings getting carried to Camcorder when switching from
            //camera to camcorder as Zoom is not implemented for Camcorder as of now.
            //mCameraEnabled will be set to 1 in startPreview of Camera, so that all
            //the camera settings will be retained for camera.
            mCameraEnabled = 0;
            mParameters = mCameraDevice.getParameters();
            mParameters.set("camera_enabled",String.valueOf(mCameraEnabled));
            mCameraDevice.setParameters(mParameters);
            mCameraDevice.stopPreview();
        }
        mPreviewing = false;
        // If auto focus was in progress, it would have been canceled.
        clearFocusState();
    }

    private void setCameraParameter() {
        // request the preview size, the hardware may not honor it,
        // if we depended on it we would have to query the size again
        mParameters = mCameraDevice.getParameters();

        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);
        mParameters.setPreviewSize(metrics.widthPixels, metrics.heightPixels);

        // Set picture size parameter.
        String pictureSize = mPreferences.getString(
                CameraSettings.KEY_PICTURE_SIZE,
                getString(R.string.pref_camera_picturesize_default));
        mParameters.set(PARM_PICTURE_SIZE, pictureSize);

        // Set JPEG quality parameter.
        String jpegQuality = mPreferences.getString(
                CameraSettings.KEY_JPEG_QUALITY,
                getString(R.string.pref_camera_jpegquality_default));
		int index = jpegQuality.indexOf('_',0);
		if (index != -1) {
		        jpegQuality = jpegQuality.substring(0,index);
	    }
		mParameters.set(PARM_JPEG_QUALITY, Integer.parseInt(jpegQuality));
        // Set white balance parameter.
        String whiteBalance = mPreferences.getString(
                CameraSettings.KEY_WHITE_BALANCE,
                getString(R.string.pref_camera_whitebalance_default));
        mParameters.set(PARM_WHITE_BALANCE, whiteBalance);

        // Set effect parameter.
        String effect = mPreferences.getString(
                CameraSettings.KEY_EFFECT,
                getString(R.string.pref_camera_effect_default));
        mParameters.set(PARM_EFFECT, effect);

        // Set ISO parameter.
        String iso = mPreferences.getString(
                CameraSettings.KEY_ISO,
                getString(R.string.pref_camera_iso_default));
        mParameters.set(PARM_ISO, iso);

        // Set Auto exposure parameter.
        String auto_exposure = mPreferences.getString(
               CameraSettings.KEY_AUTOEXPOSURE,
               getString(R.string.pref_camera_autoexposure_default));
        mParameters.set(PARM_AUTOEXPOSURE, auto_exposure);

        // Set Lens shading parameter.
        String lens_shading = mPreferences.getString(
               CameraSettings.KEY_LENSSHADING,
               getString(R.string.pref_camera_lensshading_default));
        mParameters.set(PARM_LENSSHADING, lens_shading);

        // Set Auto focus parameter.
        String auto_focus = mPreferences.getString(
               CameraSettings.KEY_AUTOFOCUS,
               getString(R.string.pref_camera_autofocus_default));
        mParameters.set(PARM_AUTOFOCUS, auto_focus);

        // Set picture format (jpeg/raw) parameter.
        String picture_format = mPreferences.getString(
               CameraSettings.KEY_PICTURE_FORMAT,
               getString(R.string.pref_camera_picture_format_default));
        mParameters.set(PARM_PICTURE_FORMAT, picture_format);

        // Set Led flash parameter.
        String led_flash = mPreferences.getString(
                CameraSettings.KEY_LEDFLASH,
                getString(R.string.pref_camera_ledflash_default));
        mParameters.set(PARM_LEDFLASH, led_flash);

        String color_effects_value = mPreferences.getString(CameraSettings.KEY_COLOR_EFFECTS, CameraSettings.DEFAULT_COLOR_EFFECTS_VALUE).toLowerCase();

        String anti_banding_value = mPreferences.getString(CameraSettings.KEY_ANTI_BANDING, CameraSettings.DEFAULT_ANTI_BANDING_VALUE).toLowerCase();
        mParameters.set(PARM_ANTIBANDING, anti_banding_value);

        mCameraEnabled = 1;

        mParameters.set("zoom", String.valueOf(mZoom));

        mParameters.set("luma-adaptation", String.valueOf(mbrightness));
        mParameters.set("camera_enabled", String.valueOf(mCameraEnabled));

        Boolean recordLocation =
              mPreferences.getBoolean("pref_camera_recordlocation_key", false);
        if(recordLocation) {
            //Reset the values when store location is selected
            mParameters.set(PARM_RECORD_LOCATION, "0");
            mParameters.set(PARM_GPS_LATITUDE,  "0");
            mParameters.set(PARM_GPS_LONGITUDE,  "0");
            mParameters.set(PARM_GPS_ALTITUDE,  "0");
        }

        try {
            mCameraDevice.setParameters(mParameters);
        } catch (IllegalArgumentException e) {
            // Ignore this error, it happens in the simulator.
        }
    }

    void gotoGallery() {
        MenuHelper.gotoCameraImageGallery(this);
    }

    private void viewLastImage() {
        if (mThumbController.isUriValid()) {
            Uri targetUri = mThumbController.getUri();
            targetUri = targetUri.buildUpon().appendQueryParameter(
                    "bucketId", ImageManager.CAMERA_IMAGE_BUCKET_ID).build();
            Intent intent = new Intent(this, ReviewImage.class);
            intent.setData(targetUri);
            intent.putExtra(MediaStore.EXTRA_FULL_SCREEN, true);
            intent.putExtra(MediaStore.EXTRA_SHOW_ACTION_ICONS, true);
            intent.putExtra("com.android.camera.ReviewMode", true);
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException ex) {
                Log.e(TAG, "review image fail", ex);
            }
        } else {
            Log.e(TAG, "Can't view last image.");
        }
    }

    private void startReceivingLocationUpdates() {
        if (mLocationManager != null) {
            try {
                mLocationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        1000,
                        0F,
                        mLocationListeners[1]);
            } catch (java.lang.SecurityException ex) {
                Log.i(TAG, "fail to request location update, ignore", ex);
            } catch (IllegalArgumentException ex) {
                Log.d(TAG, "provider does not exist " + ex.getMessage());
            }
            try {
                mLocationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        1000,
                        0F,
                        mLocationListeners[0]);
            } catch (java.lang.SecurityException ex) {
                Log.i(TAG, "fail to request location update, ignore", ex);
            } catch (IllegalArgumentException ex) {
                Log.d(TAG, "provider does not exist " + ex.getMessage());
            }
        }
    }

    private void stopReceivingLocationUpdates() {
        if (mLocationManager != null) {
            for (int i = 0; i < mLocationListeners.length; i++) {
                try {
                    mLocationManager.removeUpdates(mLocationListeners[i]);
                } catch (Exception ex) {
                    Log.i(TAG, "fail to remove location listners, ignore", ex);
                }
            }
        }
    }

    private Location getCurrentLocation() {
        // go in best to worst order
        for (int i = 0; i < mLocationListeners.length; i++) {
            Location l = mLocationListeners[i].current();
            if (l != null) return l;
        }
        return null;
    }

    private boolean isCameraIdle() {
        return mStatus == IDLE && mFocusState == FOCUS_NOT_STARTED;
    }

    private boolean isImageCaptureIntent() {
        String action = getIntent().getAction();
        return (MediaStore.ACTION_IMAGE_CAPTURE.equals(action));
    }

    private void showPostCaptureAlert() {
        if (mIsImageCaptureIntent) {
            findViewById(R.id.shutter_button).setVisibility(View.INVISIBLE);
            int[] pickIds = {R.id.btn_retake, R.id.btn_done};
            for (int id : pickIds) {
                View button = findViewById(id);
                ((View) button.getParent()).setVisibility(View.VISIBLE);
            }
        }
    }

    private void hidePostCaptureAlert() {
        if (mIsImageCaptureIntent) {
            findViewById(R.id.shutter_button).setVisibility(View.VISIBLE);
            int[] pickIds = {R.id.btn_retake, R.id.btn_done};
            for (int id : pickIds) {
                View button = findViewById(id);
                ((View) button.getParent()).setVisibility(View.GONE);
            }
        }
    }
    // The average block size of the Jpeg Image data used to calculate number
    // of images that can be stored in sdcard is hardcoded to 400Kb in MenuHelper.java.
    // The calculateRemaining API takes into account image size for
    // RawSnapshot as well. It has two predefined image values RAW_SNAPSHOT_SIZE &
    // JPEG_SNAPSHOT_SIZE selected depending upon the mode of snapshot. Their
    // values are configurable now as per OEMs choice. Default values are 6Mb
    // for RawSnapshot & 400Kb for JpegSnapshot respectively.
    private int calculateRemaining() {
        try {
                if (!ImageManager.hasStorage()) {
                    return NO_STORAGE_ERROR;
                } else {
                    String storageDirectory =
                        Environment.getExternalStorageDirectory().toString();
                    StatFs stat = new StatFs(storageDirectory);
                    float size = (float) stat.getAvailableBlocks()
                                              * (float) stat.getBlockSize();
                    float remaining = (mPictureFormat.equals("raw"))? size / RAW_SNAPSHOT_SIZE : size / JPEG_SNAPSHOT_SIZE;
                    return (int) remaining;
                }
            } catch (Exception ex) {
                // if we can't stat the filesystem then we don't know how many
                // pictures are remaining.  it might be zero but just leave it
                // blank since we really don't know.
                return CANNOT_STAT_ERROR;
            }
        }

    private int calculatePicturesRemaining() {
        mPicturesRemaining = calculateRemaining();
        return mPicturesRemaining;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);

        for (int i = 1; i <= MenuHelper.MENU_ITEM_MAX; i++) {
            menu.setGroupVisible(i, false);
        }

        // Only show the menu when camera is idle.
        if (isCameraIdle()) {
            menu.setGroupVisible(MenuHelper.GENERIC_ITEM, true);
            menu.setGroupVisible(MenuHelper.IMAGE_MODE_ITEM, true);
        }

        return true;
    }

    private void cancelAutomaticPreviewRestart() {
        mKeepAndRestartPreview = false;
        mHandler.removeMessages(RESTART_PREVIEW);
    }

    private void zoomIn()
    {
        // Zoom in upto 4x in steps of 0.5
        if (mPreviewing) {
            mParameters = mCameraDevice.getParameters();
            int mMaxZoomValue;
            try {
                mMaxZoomValue = mParameters.getInt("max-zoom-value");
            } catch ( Exception e ) {
                Log.e(TAG, "Error getting max zoom value, set to 0");
                mMaxZoomValue = 0;
            }
            Log.v(TAG, "in zoomin mzoom and maxzoom  "+ mZoom + "  " + mMaxZoomValue);
            if (mZoom < mMaxZoomValue) {
                mZoom += 1; // step size 1 :  for smooth zoom

            // Set the "zoom" parameter
            mParameters.set("zoom", String.valueOf(mZoom));
            mCameraDevice.setParameters(mParameters);
            }
        }
    }

    private void zoomOut()
    {
        // Zoom out upto 1x in steps of 0.5
        if (mPreviewing) {
            mParameters = mCameraDevice.getParameters();
            Log.v(TAG, "in zoomout mzoom "+ mZoom + ",  minzoom 0 ");
            if (mZoom > 0) {
                mZoom -= 1; // step size 1 :  for smooth zoom

            // Set the "zoom" parameter
            mParameters.set("zoom", String.valueOf(mZoom));
            mCameraDevice.setParameters(mParameters);
            }
        }
    }

/*   @Override
    public boolean onTouchEvent(MotionEvent ev) {
        int action = ev.getAction();
        float x = ev.getX();
        float y = ev.getY();
        long eventTime = ev.getEventTime();

        switch (ev.getAction()) {
        case MotionEvent.ACTION_DOWN:
            if (mZoomControls.getVisibility() == View.GONE) {
                mZoomControls.show();
            }
            break;
        }
        return true;
    } */

    private ZoomControls createZoomControls() {
        if (mZoomControls == null) {
            mZoomControls = new ZoomControls (this);
            mZoomControlRunnable = new Runnable() {
                    public void run() {
                        mZoomControls.hide();

                    }
            };
            /*The zoom speed can be set here by the OEM to match their
             * requirements*/
            mZoomControls.setZoomSpeed(100);
            mZoomControls.setOnZoomInClickListener(new OnClickListener() {
                    public void onClick(View v) {
                        // mHandler.removeCallbacks(mZoomControlRunnable);
                        // mHandler.postDelayed(mZoomControlRunnable,
                        // ZOOM_CONTROLS_TIMEOUT);
                        zoomIn();
                    }
                });
            mZoomControls.setOnZoomOutClickListener(new OnClickListener() {
                    public void onClick(View v) {
                        //          mHandler.removeCallbacks(mZoomControlRunnable);
                        //         mHandler.postDelayed(mZoomControlRunnable,
                        //              ZOOM_CONTROLS_TIMEOUT);
                        zoomOut();
                    }
                });
        }
        return mZoomControls;
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);

        if (mIsImageCaptureIntent) {
            // No options menu for attach mode.
            return false;
        } else {
            addBaseMenuItems(menu);
        }
        return true;
    }

    private void addBaseMenuItems(Menu menu) {
        MenuHelper.addSwitchModeMenuItem(menu, this, true);
        {
            MenuItem gallery = menu.add(
                    MenuHelper.IMAGE_MODE_ITEM, MENU_GALLERY_PHOTOS, 0,
                    R.string.camera_gallery_photos_text)
                    .setOnMenuItemClickListener(new OnMenuItemClickListener() {
                public boolean onMenuItemClick(MenuItem item) {
                    gotoGallery();
                    return true;
                }
            });
            gallery.setIcon(android.R.drawable.ic_menu_gallery);
            mGalleryItems.add(gallery);
        }
        {
            MenuItem gallery = menu.add(
                    MenuHelper.VIDEO_MODE_ITEM, MENU_GALLERY_VIDEOS, 0,
                    R.string.camera_gallery_photos_text)
                    .setOnMenuItemClickListener(new OnMenuItemClickListener() {
                public boolean onMenuItemClick(MenuItem item) {
                    gotoGallery();
                    return true;
                }
            });
            gallery.setIcon(android.R.drawable.ic_menu_gallery);
            mGalleryItems.add(gallery);
        }

        MenuItem item = menu.add(MenuHelper.GENERIC_ITEM, MENU_SETTINGS,
                0, R.string.settings)
                .setOnMenuItemClickListener(new OnMenuItemClickListener() {
            public boolean onMenuItemClick(MenuItem item) {
                // Keep the camera instance for a while.
                // This avoids re-opening the camera and saves time.
                CameraHolder.instance().keep();

                Intent intent = new Intent();
                intent.setClass(Camera.this, CameraSettings.class);
                startActivity(intent);
                return true;
            }
        });
        item.setIcon(android.R.drawable.ic_menu_preferences);
    }

    public boolean onSwitchChanged(Switcher source, boolean onOff) {
        if (onOff == SWITCH_VIDEO) {
            if (!isCameraIdle()) return false;
            MenuHelper.gotoVideoMode(this);
        }
        return true;
    }
}

class FocusRectangle extends View {

    @SuppressWarnings("unused")
    private static final String TAG = "FocusRectangle";

    public FocusRectangle(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    private void setDrawable(int resid) {
        setBackgroundDrawable(getResources().getDrawable(resid));
    }

    public void showStart() {
        setDrawable(R.drawable.focus_focusing);
    }

    public void showSuccess() {
        setDrawable(R.drawable.focus_focused);
    }

    public void showFail() {
        setDrawable(R.drawable.focus_focus_failed);
    }

    public void clear() {
        setBackgroundDrawable(null);
    }
}
