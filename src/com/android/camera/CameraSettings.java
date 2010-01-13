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

import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.hardware.Camera.Parameters;
import android.os.Bundle;
import android.preference.ListPreference;
import android.preference.CheckBoxPreference;
import android.preference.PreferenceActivity;

import java.util.ArrayList;
import java.util.StringTokenizer;
import android.util.Log;

/**
 *  CameraSettings
 */
public class CameraSettings extends PreferenceActivity implements
        OnSharedPreferenceChangeListener {
    public static final String KEY_VIDEO_QUALITY =
            "pref_camera_videoquality_key";
    public static final String KEY_EFFECT = "pref_camera_effect_key";
    public static final String KEY_RECORD_FORMAT = "pref_camera_videoformat_key";
    //public static final String KEY_BRIGHTNESS = "pref_camera_brightness_key";
    public static final String KEY_VIDEO_DURATION =
            "pref_camera_video_duration_key";
    public static final String KEY_PICTURE_SIZE = "pref_camera_picturesize_key";
    //public static final String KEY_JPEG_QUALITY = "pref_camera_jpegquality_key";
    public static final String KEY_FOCUS_MODE = "pref_camera_focusmode_key";
    public static final String DEFAULT_FOCUS_MODE = "auto";
    public static final String KEY_ISO = "pref_camera_iso_key";
    public static final String KEY_AUTOEXPOSURE = "pref_camera_autoexposure_key";
    public static final String KEY_LENSSHADING = "pref_camera_lensshading_key";
    public static final String KEY_AUTOFOCUS = "pref_camera_autofocus_key";
    public static final String KEY_PICTURE_FORMAT = "pref_camera_pictureformat_key";
    public static final String KEY_LEDFLASH = "pref_camera_ledflash_key";
    public static final String DEFAULT_VIDEO_QUALITY_VALUE = "QCIF";
    public static final boolean DEFAULT_VIDEO_RECORD_FORMAT = true;

    public static final String KEY_AUDIO_RECORD_FORMAT = "pref_camcorder_audioformat_key";
    public static final String DEFAULT_AUDIO_RECORD_FORMAT_VALUE = "AMRNB";

    /* Uncomment to enable Auto Flash UI setting
    public static final String KEY_AUTO_FLASH = "pref_camera_autoflash_key";
    public static final String DEFAULT_AUTO_FLASH_VALUE = "Auto";
    */

    /* Uncomment to enable Auto focus UI setting
    public static final String KEY_AUTO_FOCUS = "pref_camera_autofocus_key";
    public static final boolean DEFAULT_AUTO_FOCUS_VALUE = false;
    */

    public static final String KEY_JPEG_QUALITY = "pref_camera_jpegquality_key";
    public static final String DEFAULT_JPEG_QUALITY_VALUE = "85";
    public static final String TAG = "CameraSettings";

    /* Uncomment to enable Auto Detection UI setting
    public static final String KEY_AUTO_DETECTION = "pref_camera_autodetection_key";
    public static final boolean DEFAULT_AUTO_DETECTION_VALUE = false;
    */
    public static final int DEFAULT_VIDEO_DURATION_VALUE = 1;
    public static final String KEY_WHITE_BALANCE = "pref_camera_whitebalance_key";
    public static final String DEFAULT_WHITE_BALANCE_VALUE = "Auto";

    public static final String KEY_COLOR_EFFECTS = "pref_camera_coloreffects_key";
    public static final String DEFAULT_COLOR_EFFECTS_VALUE = "None";

    /* Uncomment to enable Shutter Sound UI setting
    public static final String KEY_SHUTTER_SOUND = "pref_camera_shuttersound_key";
    public static final boolean DEFAULT_SHUTTER_SOUND_VALUE = true;
    */

    public static final String KEY_ANTI_BANDING = "pref_camera_antibanding_key";
    public static final String DEFAULT_ANTI_BANDING_VALUE = "off";

    public static final String DEFAULT_PICTURE_SIZE_VALUE = "VGA";

    public static final int DEFAULT_VIDEO_FRAME_RATE = 30;


    private CheckBoxPreference mVideoRecordFormat;
    private ListPreference mAudioRecordFormat;
    private ListPreference mVideoQuality;
    /* Uncomment to enable Auto Flash UI setting
    private ListPreference mAutoFlash;
    */
    /* Uncomment to enable Auto focus UI setting
    private CheckBoxPreference mAutoFocus;
    */

    /* Uncomment to enable Auto Detection UI setting
    private CheckBoxPreference mAutoDetection;
    */

    /* Uncomment to enable Shutter Sound UI setting
    private CheckBoxPreference mShutterSound;
    */

    private ListPreference mAntiBanding;

    private ListPreference mWhiteBalance;
    private ListPreference mEffect;
//    private ListPreference mBrightness;
    private ListPreference mVideoDuration;
    private ListPreference mPictureSize;
    private ListPreference mJpegQuality;
    private ListPreference mFocusMode;
    private ListPreference mIso;
    private ListPreference mAutoexposure;
    private ListPreference mLensshading;
    private ListPreference mAutofocus;
    private ListPreference mPictureFormat;
    private ListPreference mLedflash;

    private Parameters mParameters;
    private android.hardware.Camera device;
    public CameraSettings()
    {
    }

    /** Called with the activity is first created. */
    @Override
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        addPreferencesFromResource(R.xml.camera_preferences);

        initUI();
    }

    @Override
    protected void onResume() {
        super.onResume();

        updateVideoQualitySummary();
        updateWhiteBalanceSummary();
        updateEffectSummary();
        //updateVideoFormat();
        changeVideoFormat();
        updateAudioFormatSummary();
        updateJpegQuality();
        /* Uncomment to enable Auto Flash UI setting
        updateAutoFlash();
        */
        /* Uncomment to enable Auto Detection UI setting
        updateAutoDetection();
        */
        /* Uncomment to enable Shutter Sound UI setting
        updateShutterSound();
        */
        updateAntiBanding();
        updatePictureSize();
//        updateBrightnessSummary();
        updateVideoDurationSummary();
        updatePictureSizeSummary();
        updateJpegQualitySummary();
        updateFocusModeSummary();
        updateIsoSummary();
        updateAutoexposureSummary();
        updateLensshadingSummary();
        updateAutofocusSummary();
        updatePictureformatSummary();
        updateLedflashSummary();

    }

    private void initUI() {
        mVideoQuality = (ListPreference) findPreference(KEY_VIDEO_QUALITY);
        mVideoRecordFormat = (CheckBoxPreference) findPreference(KEY_RECORD_FORMAT); 
        mAudioRecordFormat = (ListPreference) findPreference(KEY_AUDIO_RECORD_FORMAT);
        /* Uncomment to enable Auto focus UI setting
        mAutoFocus = (CheckBoxPreference) findPreference(KEY_AUTO_FOCUS);
        */
        mJpegQuality = (ListPreference) findPreference(KEY_JPEG_QUALITY);
        /* Uncomment to enable Auto Flash UI setting
        mAutoFlash = (ListPreference) findPreference(KEY_AUTO_FLASH);
        */
        /* Uncomment to enable Auto Detection UI setting
        mAutoDetection = (CheckBoxPreference) findPreference(KEY_AUTO_DETECTION);
        */
        mWhiteBalance = (ListPreference) findPreference(KEY_WHITE_BALANCE);
        /* Uncomment to enable Shutter Sound UI setting
        mShutterSound = (CheckBoxPreference) findPreference(KEY_SHUTTER_SOUND);
        */
        mAntiBanding = (ListPreference) findPreference(KEY_ANTI_BANDING);
        mPictureSize = (ListPreference) findPreference(KEY_PICTURE_SIZE);
        mEffect = (ListPreference) findPreference(KEY_EFFECT);

//        mBrightness = (ListPreference) findPreference(KEY_BRIGHTNESS);
        mVideoDuration = (ListPreference) findPreference(KEY_VIDEO_DURATION);

        getPreferenceScreen().getSharedPreferences().registerOnSharedPreferenceChangeListener(this);

        mFocusMode = (ListPreference) findPreference(KEY_FOCUS_MODE);
        mIso = (ListPreference) findPreference(KEY_ISO);
        mAutoexposure = (ListPreference) findPreference(KEY_AUTOEXPOSURE);
        mLensshading = (ListPreference) findPreference(KEY_LENSSHADING);
        mAutofocus = (ListPreference) findPreference(KEY_AUTOFOCUS);
        mPictureFormat = (ListPreference) findPreference(KEY_PICTURE_FORMAT);
        mLedflash = (ListPreference) findPreference(KEY_LEDFLASH);

        getPreferenceScreen().getSharedPreferences().
                registerOnSharedPreferenceChangeListener(this);

        // Get parameters.
        try {
            device = CameraHolder.instance().open();
        } catch (RuntimeException e) {
            return;
        }

        mParameters = device.getParameters();
        CameraHolder.instance().release();
        try {
            // Create effect settings.
            createSettings(mEffect, Camera.SUPPORTED_EFFECT,
                           R.array.pref_camera_effect_entries,
                           R.array.pref_camera_effect_entryvalues);

            // Create picture size settings.
            createSettings(mPictureSize, Camera.SUPPORTED_PICTURE_SIZE,
                           R.array.pref_camera_picturesize_entries,
                           R.array.pref_camera_picturesize_entryvalues);

            // Create iso settings.
            createSettings(mIso, Camera.SUPPORTED_ISO,
                           R.array.pref_camera_iso_entries,
                           R.array.pref_camera_iso_entryvalues);

            // Create auto exposure settings.
            createSettings(mAutoexposure,
                           Camera.SUPPORTED_AUTOEXPOSURE,
                           R.array.pref_camera_autoexposure_entries,
                           R.array.pref_camera_autoexposure_entryvalues);

            // Create lens shading settings.
            createSettings(mLensshading,
                           Camera.SUPPORTED_LENSSHADING,
                           R.array.pref_camera_lensshading_entries,
                           R.array.pref_camera_lensshading_entryvalues);

            // Create auto focus settings.
            createSettings(mAutofocus,
                           Camera.SUPPORTED_AUTOFOCUS,
                           R.array.pref_camera_autofocus_entries,
                           R.array.pref_camera_autofocus_entryvalues);

            // Create picture format  settings.
            createSettings(mPictureFormat,
                           Camera.SUPPORTED_PICTURE_FORMAT,
                           R.array.pref_camera_picture_format_entries,
                           R.array.pref_camera_picture_format_entryvalues);

            // Create led flash settings.
            createSettings(mLedflash, Camera.SUPPORTED_LEDFLASH,
                            R.array.pref_camera_ledflash_entries,
                            R.array.pref_camera_ledflash_entryvalues);

            // Create video quality settings
            createSettings(mVideoQuality, VideoCamera.SUPPORTED_VIDEOQUALITY,
                            R.array.pref_camera_videoquality_entries,
                            R.array.pref_camera_videoquality_entryvalues);

            // Set default JPEG quality value if it is empty.
            if (mJpegQuality.getValue() == null) {
                mJpegQuality.setValue(getString(
                    R.string.pref_camera_jpegquality_default));
            }

            // Set default focus mode value if it is empty.
            if (mFocusMode.getValue() == null) {
                mFocusMode.setValue(getString(
                    R.string.pref_camera_focusmode_default));
            }
        } catch (Exception e) {
            Log.e(TAG, "String resources not available for the selected langauge , using default ");
        }
    }

    private void createSettings(
            ListPreference pref, String paramName, int prefEntriesResId,
            int prefEntryValuesResId) {
        // Disable the preference if the parameter is not supported.
        String supportedParamStr = mParameters.get(paramName);
        if (supportedParamStr == null) {
            pref.setEnabled(false);
            return;
        }

        // Get the supported parameter settings.
        StringTokenizer tokenizer = new StringTokenizer(supportedParamStr, ",");
        ArrayList<CharSequence> supportedParam = new ArrayList<CharSequence>();
        while (tokenizer.hasMoreElements()) {
            supportedParam.add(tokenizer.nextToken());
        }

        // Prepare setting entries and entry values.
        String[] allEntries = getResources().getStringArray(prefEntriesResId);
        String[] allEntryValues = getResources().getStringArray(
                prefEntryValuesResId);
        ArrayList<CharSequence> entries = new ArrayList<CharSequence>();
        ArrayList<CharSequence> entryValues = new ArrayList<CharSequence>();
        for (int i = 0, len = allEntryValues.length; i < len; i++) {
            int found = supportedParam.indexOf(allEntryValues[i]);
            if (found != -1) {
                entries.add(allEntries[i]);
                entryValues.add(allEntryValues[i]);
            }
        }
        // Set entries and entry values to list preference.
        pref.setEntries(entries.toArray(new CharSequence[entries.size()]));
        pref.setEntryValues(entryValues.toArray(
                new CharSequence[entryValues.size()]));

        // Set the value to the first entry if it is invalid.
        String value = pref.getValue();
        int index = pref.findIndexOfValue(value);
        if (index == -1) {
            pref.setValueIndex(0);
        }
    }

    private void changeVideoFormat() {
        boolean VideoFormatValue = mVideoRecordFormat.isChecked();
        mVideoRecordFormat.setSummary(VideoFormatValue ? "Recording in MPEG4 format" : "Recording in H263 format" );
    }

    /* Uncomment to enable Auto focus UI setting
    private void updateAutoFocus() {
        boolean autoFocusValue = mAutoFocus.isChecked();
        mAutoFocus.setSummary(autoFocusValue ? "Focus On" : "Focus Off");
    }
    */

    private void updateJpegQuality() {
        String JpegQualityValue = mJpegQuality.getValue();
        mJpegQuality.setSummary(JpegQualityValue);
    }

    /* Uncomment to enable Auto Flash UI setting
    private void updateAutoFlash() {
        String autoFlashValue = mAutoFlash.getValue();
        mAutoFlash.setSummary(autoFlashValue);
    }
    */

    /* Uncomment to enable Auto Detection UI setting
    private void updateAutoDetection() {
        boolean autoDetectionValue = mAutoDetection.isChecked();
        mAutoDetection.setSummary(autoDetectionValue ? "Auto Detection Enabled" : "Auto Detection Disabled");
    }
    */

    /* Uncomment to enable Shutter Sound UI setting
    private void updateShutterSound() {
        boolean shutterSoundValue = mShutterSound.isChecked();
        mShutterSound.setSummary(shutterSoundValue ? "Play Shutter Sound when photo is taken" : "Don't play Shutter Sound when photo is taken");
    }
    */

    private void updateAntiBanding() {
        String antiBandingValue = mAntiBanding.getValue();
        mAntiBanding.setSummary(antiBandingValue);
    }

    private void updatePictureSize() {
        String pictureSizeValue = mPictureSize.getValue();
        mPictureSize.setSummary(pictureSizeValue);
    }

    private static int getIntPreference(ListPreference preference, int defaultValue) {
        String s = preference.getValue();
        int result = defaultValue;
        try {
            result = Integer.parseInt(s);
        } catch (NumberFormatException e) {
            // Ignore, result is already the default value.
        }
        return result;
    }

    private void updateVideoQualitySummary() {
        mVideoQuality.setSummary(mVideoQuality.getEntry());
    }

    private void updateEffectSummary() {
        mEffect.setSummary(mEffect.getEntry());
    }

    private void updateWhiteBalanceSummary() {
        mWhiteBalance.setSummary(mWhiteBalance.getEntry());
    }

    private void updateAudioFormatSummary() {
        mAudioRecordFormat.setSummary(mAudioRecordFormat.getEntry());
    }

/*    private void updateBrightnessSummary() {
        mBrightness.setSummary(mBrightness.getEntry());
    }
*/
    private void updateVideoDurationSummary() {
        mVideoDuration.setSummary(mVideoDuration.getEntry());
    }

    private void updatePictureSizeSummary() {
        mPictureSize.setSummary(mPictureSize.getEntry());
    }

    private void updateJpegQualitySummary() {
        mJpegQuality.setSummary(mJpegQuality.getEntry());
    }

    private void updateFocusModeSummary() {
        mFocusMode.setSummary(mFocusMode.getEntry());
    }

    private void updateIsoSummary() {
        mIso.setSummary(mIso.getEntry());
    }

    private void updateAutoexposureSummary() {
        mAutoexposure.setSummary(mAutoexposure.getEntry());
    }

    private void updateLensshadingSummary() {
        mLensshading.setSummary(mLensshading.getEntry());
    }

    private void updateAutofocusSummary() {
        mAutofocus.setSummary(mAutofocus.getEntry());
    }

    private void updatePictureformatSummary() {
        mPictureFormat.setSummary(mPictureFormat.getEntry());
    }
    private void updateLedflashSummary() {
        mLedflash.setSummary(mLedflash.getEntry());
    }



    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences,
            String key) {
        if (key.equals(KEY_VIDEO_QUALITY)) {
            updateVideoQualitySummary();
        }
        else if (key.equals(KEY_RECORD_FORMAT)) {
            changeVideoFormat();
        }
        else if (key.equals(KEY_AUDIO_RECORD_FORMAT)) {
            updateAudioFormatSummary();
        }
        /* Uncomment to enable Auto Flash UI setting
           else if (key.equals(KEY_AUTO_FLASH)) {
           updateAutoFlash();
           } */
        /* Uncomment to enable Auto focus UI setting
           else if (key.equals(KEY_AUTO_FOCUS)) {
           updateAutoFocus();
           } */
        else if (key.equals(KEY_JPEG_QUALITY)) {
            updateJpegQuality();
        }
        /* Uncomment to enable Auto Detection UI setting
           else if (key.equals(KEY_AUTO_DETECTION)) {
           updateAutoDetection();
           } */
        else if (key.equals(KEY_WHITE_BALANCE)) {
            updateWhiteBalanceSummary();
        }
        /* Uncomment to enable Shutter Sound UI setting
           else if (key.equals(KEY_SHUTTER_SOUND)) {
           updateShutterSound();
           } */
        else if (key.equals(KEY_ANTI_BANDING)) {
            updateAntiBanding();
        }
        else if (key.equals(KEY_EFFECT)) {
            updateEffectSummary();
        } else if (key.equals(KEY_ISO)) {
            updateIsoSummary();
        } else if (key.equals(KEY_AUTOEXPOSURE)) {
            updateAutoexposureSummary();
        } else if (key.equals(KEY_LENSSHADING)) {
            updateLensshadingSummary();
        } else if (key.equals(KEY_AUTOFOCUS)) {
            updateAutofocusSummary();
        } else if (key.equals(KEY_PICTURE_FORMAT)) {
            updatePictureformatSummary();
        } else if (key.equals(KEY_LEDFLASH)) {
            updateLedflashSummary();
        } else if (key.equals(KEY_VIDEO_DURATION)) {
            updateVideoDurationSummary();
        } else if (key.equals(KEY_PICTURE_SIZE)) {
            updatePictureSizeSummary();
        } else if (key.equals(KEY_JPEG_QUALITY)) {
            updateJpegQualitySummary();
        } else if (key.equals(KEY_FOCUS_MODE)) {
            updateFocusModeSummary();
        }
        /* Uncomment to enable Picture Size UI setting */
        else if (key.equals(KEY_PICTURE_SIZE)) {
            updatePictureSize();
        }
    }
}
