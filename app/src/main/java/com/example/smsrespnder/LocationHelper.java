package com.example.smsrespnder;


import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;
import android.telephony.SmsManager;
import android.util.Log;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

public class LocationHelper {

    private static final String TAG = "LocationHelper";
    private final FusedLocationProviderClient fusedLocationClient;
    Context context;

    public LocationHelper(Context context) {
        this.context = context;
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(context);
    }

    @SuppressLint("MissingPermission")
    public void requestLocationAndReply(final String recipientPhoneNumber) {

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        String replyMessage;

                        if (location != null) {
                            double lat = location.getLatitude();
                            double lng = location.getLongitude();


                            replyMessage = String.format(
                                    "girl, heres your location : LAT: %.4f, LNG: %.4f.",
                                    lat, lng, lat, lng);

                        } else {
                            Log.e(TAG, "Location is null. Check if location services are enabled.");
                            replyMessage = "Error: Unable to get location. Location services might be off on the device.";
                        }

                        sendSmsReply(recipientPhoneNumber, replyMessage);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting location: " + e.getMessage());
                    sendSmsReply(recipientPhoneNumber, "Error: Failed to retrieve location.");
                });
    }

    private void sendSmsReply(String phoneNumber, String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(phoneNumber, null, message, null, null);
            Log.d(TAG, "SMS Reply Sent to " + phoneNumber);
        } catch (Exception e) {
            Log.e(TAG, "SMS sending failed: " + e.getMessage());
        }
    }
}