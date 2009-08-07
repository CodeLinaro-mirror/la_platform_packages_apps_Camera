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
import android.os.Bundle;
import android.preference.ListPreference;
import android.preference.CheckBoxPreference;
import android.preference.PreferenceActivity;

/**
 *  CameraSettings
 */
public class CameraSettings extends PreferenceActivity
    implements OnSharedPreferenceChangeListener
{
    public static final String KEY_VIDEO_QUALITY = "pref_camera_videoquality_key";
    public static final String KEY_RECORD_FORMAT = "pref_camera_videoformat_key";
    public static final boolean DEFAULT_VIDEO_QUALITY_VALUE = true;
    public static final boolean DEFAULT_VIDEO_RECORD_FORMAT = true;

    /* Uncomment to enable Auto Flash UI setting
    public static final String KEY_AUTO_FLASH = "pref_camera_autoflash_key";
    public static final String DEFAULT_AUTO_FLASH_VALUE = "Auto";
    */

    /* Uncomment to enable Auto focus UI setting
    public static final String KEY_AUTO_FOCUS = "pref_camera_autofocus_key";
    public static final boolean DEFAULT_AUTO_FOCUS_VALUE = false;
    */

    public static final String KEY_FLIP = "pref_camera_flip_key";
    public static final String DEFAULT_FLIP_VALUE = "0";

    public static final String KEY_JPEG_QUALITY = "pref_camera_jpeg_quality_key";
    public static final String DEFAULT_JPEG_QUALITY_VALUE = "85";
   
    /* Uncomment to enable Auto Detection UI setting
    public static final String KEY_AUTO_DETECTION = "pref_camera_autodetection_key";
    public static final boolean DEFAULT_AUTO_DETECTION_VALUE = false;
    */
 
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

    public static final String KEY_PICTURE_SIZE = "pref_camera_picturesize_key";
    public static final String DEFAULT_PICTURE_SIZE_VALUE = "VGA";

    public static final int DEFAULT_VIDEO_FRAME_RATE = 20;


    private CheckBoxPreference mVideoRecordFormat;
    private ListPreference mVideoQuality;
    /* Uncomment to enable Auto Flash UI setting
    private ListPreference mAutoFlash;
    */
    /* Uncomment to enable Auto focus UI setting
    private CheckBoxPreference mAutoFocus;
    */
    private ListPreference mFlip;
    private ListPreference mJpegQuality;
    /* Uncomment to enable Auto Detection UI setting
    private CheckBoxPreference mAutoDetection;
    */
    private ListPreference mWhiteBalance;
    private ListPreference mColorEffects;
    /* Uncomment to enable Shutter Sound UI setting
    private CheckBoxPreference mShutterSound;
    */
    private ListPreference mAntiBanding;
    private ListPreference mPictureSize;


    public CameraSettings()
    {
    }

    /** Called with the activity is first created. */
    @Override
    public void onCreate(Bundle icicle)
    {
        super.onCreate(icicle);
        addPreferencesFromResource(R.xml.camera_preferences);

        initUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateVideoQuality();
        changeVideoFormat();
        updateFlip();
        updateJpegQuality();
        /* Uncomment to enable Auto Flash UI setting
        updateAutoFlash();
        */
        /* Uncomment to enable Auto Detection UI setting
        updateAutoDetection();
        */
        updateWhiteBalance();
        updateColorEffects();
        /* Uncomment to enable Shutter Sound UI setting
        updateShutterSound();
        */
        updateAntiBanding();
        updatePictureSize();
    }

    private void initUI() {
        mVideoQuality = (ListPreference) findPreference(KEY_VIDEO_QUALITY);
        mVideoRecordFormat = (CheckBoxPreference) findPreference(KEY_RECORD_FORMAT); 
        /* Uncomment to enable Auto focus UI setting
        mAutoFocus = (CheckBoxPreference) findPreference(KEY_AUTO_FOCUS);
        */
        mFlip = (ListPreference) findPreference(KEY_FLIP);
        mJpegQuality = (ListPreference) findPreference(KEY_JPEG_QUALITY);
        /* Uncomment to enable Auto Flash UI setting
        mAutoFlash = (ListPreference) findPreference(KEY_AUTO_FLASH);
        */
        /* Uncomment to enable Auto Detection UI setting
        mAutoDetection = (CheckBoxPreference) findPreference(KEY_AUTO_DETECTION);
        */
        mWhiteBalance = (ListPreference) findPreference(KEY_WHITE_BALANCE);
        mColorEffects = (ListPreference) findPreference(KEY_COLOR_EFFECTS);
        /* Uncomment to enable Shutter Sound UI setting
        mShutterSound = (CheckBoxPreference) findPreference(KEY_SHUTTER_SOUND);
        */
        mAntiBanding = (ListPreference) findPreference(KEY_ANTI_BANDING);
        mPictureSize = (ListPreference) findPreference(KEY_PICTURE_SIZE);

        getPreferenceScreen().getSharedPreferences().registerOnSharedPreferenceChangeListener(this);
    }

    private void updateVideoQuality() {
        boolean vidQualityValue = getBooleanPreference(mVideoQuality, DEFAULT_VIDEO_QUALITY_VALUE);
        int vidQualityIndex = vidQualityValue ? 1 : 0;
        String[] vidQualities =
            getResources().getStringArray(R.array.pref_camera_videoquality_entries);
        String vidQuality = vidQualities[vidQualityIndex];
        mVideoQuality.setSummary(vidQuality);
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
    private void updateFlip() {
        String FlipValue = mFlip.getValue();
        mFlip.setSummary(FlipValue);
    }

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

    private void updateWhiteBalance() {
        String whiteBalanceValue = mWhiteBalance.getValue();
        mWhiteBalance.setSummary(whiteBalanceValue);
    }

    private void updateColorEffects() {
        String colorEffectsValue = mColorEffects.getValue();
        mColorEffects.setSummary(colorEffectsValue);
    }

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

    private boolean getBooleanPreference(ListPreference preference, boolean defaultValue) {
        return getIntPreference(preference, defaultValue ? 1 : 0) != 0;
    }

    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences,
            String key) {
           if (key.equals(KEY_VIDEO_QUALITY)) {
               updateVideoQuality();
           }
           else if (key.equals(KEY_RECORD_FORMAT)) {
               changeVideoFormat();
           }
           /* Uncomment to enable Auto Flash UI setting
           else if (key.equals(KEY_AUTO_FLASH)) {
               updateAutoFlash();
           } */
           /* Uncomment to enable Auto focus UI setting
           else if (key.equals(KEY_AUTO_FOCUS)) {
               updateAutoFocus();
           } */
           else if (key.equals(KEY_FLIP)) {
               updateFlip();
           }
           else if (key.equals(KEY_JPEG_QUALITY)) {
               updateJpegQuality();
           }
           /* Uncomment to enable Auto Detection UI setting
           else if (key.equals(KEY_AUTO_DETECTION)) {
               updateAutoDetection();
           } */
           else if (key.equals(KEY_WHITE_BALANCE)) {
               updateWhiteBalance();
           }
           else if (key.equals(KEY_COLOR_EFFECTS)) {
               updateColorEffects();
           }
           /* Uncomment to enable Shutter Sound UI setting
           else if (key.equals(KEY_SHUTTER_SOUND)) {
               updateShutterSound();
           } */
           else if (key.equals(KEY_ANTI_BANDING)) {
               updateAntiBanding();
           }
           else if (key.equals(KEY_PICTURE_SIZE)) {
               updatePictureSize();
           }
    }
}

