/* Copyright (c) 2009, Code Aurora Forum. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package com.android.camera;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.os.Process;
import android.util.Log;
import com.android.camera.gallery.IImageList;

import java.io.IOException;

public class ThumbnailScannerService extends Service implements Runnable
{
    private static final String TAG = "ThumbnailScannerService";

    private volatile Looper mServiceLooper;
    private volatile ServiceHandler mServiceHandler;
    private PowerManager.WakeLock mWakeLock;

    private void scan() {
        // don't sleep while scanning
        mWakeLock.acquire();

        /*
         * Get the list of image files on external media and create/store
         * thumbnails and mini thumbnails for the same.
         */
        if (ImageManager.hasStorage(true)) {
            ImageManager.ensureOSXCompatibleFolder();
            IImageList allImages = ImageManager.allImages(
                                                getContentResolver(),
                                                ImageManager.DataLocation.EXTERNAL,
                                                ImageManager.INCLUDE_IMAGES,
                                                ImageManager.SORT_ASCENDING);
            int count = allImages.getCount();
            int i;
            try {
                for (i = 0 ; i < count ; i++) {
                    allImages.checkThumbnail(i);
                }
            } catch(IOException e) {
                Log.e(TAG, "Unable to save thumbnails on sdcard.");
            }

            /*
             * Close mini thumbdata file and invalidate DB cursor
             */
            allImages.deactivate();
        }
        mWakeLock.release();
    }

    @Override
    public void onCreate()
    {
        PowerManager pm = (PowerManager)getSystemService(Context.POWER_SERVICE);
        mWakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, TAG);

        /*
         * Start up the thread running the service.  Note that we create a
         * separate thread because the service normally runs in the process's
         * main thread, which we don't want to block.
         */
        Thread thr = new Thread(null, this, TAG);
        thr.start();
    }

    @Override
    public void onStart(Intent intent, int startId)
    {
        /*
         * Loop until mServiceHandler is initialized by the thread,
         * ThumbnailScannerService, created in onCreate() method.
         */
        while (mServiceHandler == null) {
            synchronized (this) {
                try {
                    /*
                     * Poll for mServiceHanlder every 100msec
                     */
                    wait(100);
                } catch (InterruptedException e) {
                }
            }
        }

        Message msg = mServiceHandler.obtainMessage();
        msg.arg1 = startId;
        msg.obj = intent.getExtras();
        mServiceHandler.sendMessage(msg);
    }

    @Override
    public void onDestroy()
    {
        // Make sure thread has started before telling it to quit.
        while (mServiceLooper == null) {
            synchronized (this) {
                try {
                    wait(100);
                } catch (InterruptedException e) {
                }
            }
        }
        mServiceLooper.quit();
    }

    public void run()
    {
        Process.setThreadPriority(Process.THREAD_PRIORITY_LOWEST);
        Looper.prepare();

        mServiceLooper = Looper.myLooper();
        mServiceHandler = new ServiceHandler();

        Looper.loop();
    }

    @Override
    public IBinder onBind(Intent intent)
    {
        return null;
    }

    private final class ServiceHandler extends Handler
    {
        @Override
        public void handleMessage(Message msg)
        {
            try {
                scan();
            } catch (Exception e) {
                Log.e(TAG, "Exception in handleMessage", e);
            }

            stopSelf(msg.arg1);
        }
    };
}
