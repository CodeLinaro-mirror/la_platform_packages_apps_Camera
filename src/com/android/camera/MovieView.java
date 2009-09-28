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
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;

/**
 * This activity plays a video from a specified URI.
 */
public class MovieView extends Activity  {
    @SuppressWarnings("unused")
    private static final String TAG = "MovieView";

    private MovieViewControl mControl;
    private boolean mFinishOnCompletion;

    @Override
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        setContentView(R.layout.movie_view);
        View rootView = findViewById(R.id.root);
        Intent intent = getIntent();
        mControl = new MovieViewControl(rootView, this, intent.getData()) {
            @Override
            public void onCompletion() {
                if (mFinishOnCompletion) {
                    finish();
                }
            }
        };
        if (intent.hasExtra(MediaStore.EXTRA_SCREEN_ORIENTATION)) {
            int orientation = intent.getIntExtra(
                    MediaStore.EXTRA_SCREEN_ORIENTATION,
                    ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
            if (orientation != getRequestedOrientation()) {
                setRequestedOrientation(orientation);
            }
        }
        mFinishOnCompletion = intent.getBooleanExtra(
                MediaStore.EXTRA_FINISH_ON_COMPLETION, true);

/*        mUri = intent.getData();

        // For streams that we expect to be slow to start up, show a
        // progress spinner until playback starts.
        String scheme = mUri.getScheme();
        if ("http".equalsIgnoreCase(scheme)
                || "rtsp".equalsIgnoreCase(scheme)) {
            mHandler.postDelayed(mPlayingChecker, 250);
        } else {
            mProgressView.setVisibility(View.GONE);
        }

        mVideoView.setOnErrorListener(this);
        mVideoView.setOnCompletionListener(this);
        mVideoView.setVideoURI(mUri);
        mVideoView.setMediaController(new MediaController(this));

        // make the video view handle keys for seeking and pausing
        mVideoView.requestFocus();

        Intent i = new Intent(SERVICECMD);
        i.putExtra(CMDNAME, CMDPAUSE);
        sendBroadcast(i);
        {
            final Integer bookmark = getBookmark();
            if (bookmark != null) {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle(R.string.resume_playing_title);
                builder.setMessage(String.format(
                        getString(R.string.resume_playing_message),
                        MenuHelper.formatDuration(this, bookmark)));
                builder.setOnCancelListener(new OnCancelListener() {
                    public void onCancel(DialogInterface dialog) {
                        finish();
                    }});
                builder.setPositiveButton(R.string.resume_playing_resume,
                        new OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        mVideoView.seekTo(bookmark);
                        mVideoView.start();
                    }});
                builder.setNegativeButton(R.string.resume_playing_restart,
                        new OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        mVideoView.start();
                    }});
                builder.show();
            } else {
                mVideoView.start();
            }
        }
    }

    private static boolean uriSupportsBookmarks(Uri uri) {
        String scheme = uri.getScheme();
        String authority = uri.getAuthority();
        return ("content".equalsIgnoreCase(scheme)
                && MediaStore.AUTHORITY.equalsIgnoreCase(authority));
    }

    private Integer getBookmark() {

        if (!uriSupportsBookmarks(mUri)) {
            return null;
        }

        String scheme = mUri.getScheme();
        if ("content".equalsIgnoreCase(scheme)) {
            String[] projection = new String[]{
                    Video.VideoColumns.DURATION,
                    Video.VideoColumns.BOOKMARK};
            try {
                Cursor cursor = getContentResolver().query(mUri, projection, null, null, null);
                if (cursor != null) {
                    try {
                        if ( cursor.moveToFirst() ) {
                            int duration = getCursorInteger(cursor, 0);
                            int bookmark = getCursorInteger(cursor, 1);
                            final int ONE_MINUTE = 60 * 1000;
                            final int TWO_MINUTES = 2 * ONE_MINUTE;
                            final int FIVE_MINUTES = 5 * ONE_MINUTE;
                            if ((bookmark < TWO_MINUTES)
                                    || (duration < FIVE_MINUTES)
                                    || (bookmark > (duration - ONE_MINUTE))) {
                                return null;
                            }

                            return new Integer(bookmark);
                        }
                    } finally {
                        cursor.close();
                    }
                }
            } catch (SQLiteException e) {
                // ignore
            }
        }
        return null;
    }

    private int getCursorInteger(Cursor cursor, int index) {
        try {
            return cursor.getInt(index);
        } catch (SQLiteException e) {
            return 0;
        } catch (NumberFormatException e) {
            return 0;
        }

    }

    private void setBookmark(int bookmark) {

        if (!uriSupportsBookmarks(mUri)) {
            return;
        }

        String scheme = mUri.getScheme();
        if ("content".equalsIgnoreCase(scheme)) {
            ContentValues values = new ContentValues();
            values.put(Video.VideoColumns.BOOKMARK, Integer.toString(bookmark));
            try {
                getContentResolver().update(mUri, values, null, null);
            } catch (SecurityException ex) {
                // Ignore, can happen if we try to set the bookmark on a read-only resource
                // such as a video attached to GMail.
            } catch (SQLiteException e) {
                // ignore. can happen if the content doesn't support a bookmark column.
            }
       } */
    }

    @Override
    public void onPause() {
        mControl.onPause();
        super.onPause();

        unregisterReceiver(mReceiver);
    }

    @Override
    public void onResume() {
        mControl.onResume();
        super.onResume();

        IntentFilter intentFilter =
                new IntentFilter(Intent.ACTION_MEDIA_EJECT);
        intentFilter.addDataScheme("file");
        registerReceiver(mReceiver, intentFilter);
    }

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals(Intent.ACTION_MEDIA_EJECT)) {
                mControl.stopVideoPlayback();
                finish();
            }
	}
    };

}
