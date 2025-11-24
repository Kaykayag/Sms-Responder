package com.example.smsrespnder; // *** IMPORTANT: Replace with your actual package name

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;
    private TextView statusTextView;
    private Button requestButton;

    private final String[] REQUIRED_PERMISSIONS = new String[]{
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.SEND_SMS,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        statusTextView = findViewById(R.id.tv_status);
        requestButton = findViewById(R.id.btn_request_perms);


        checkPermissionsAndSetStatus();

        requestButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ActivityCompat.requestPermissions(MainActivity.this,
                        REQUIRED_PERMISSIONS,
                        PERMISSION_REQUEST_CODE);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        checkPermissionsAndSetStatus();
    }

    private void checkPermissionsAndSetStatus() {
        boolean allGranted = true;
        for (String permission : REQUIRED_PERMISSIONS) {

            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }

        if (allGranted) {

            statusTextView.setText("Status: send a message from any number ends with 1234 to get your location'''...");


            requestButton.setVisibility(View.GONE);
        } else {

            statusTextView.setText("Status: OFFLINE. Permissions REQUIRED.");


            requestButton.setVisibility(View.VISIBLE);
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean granted = true;
            for(int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    granted = false;
                    break;
                }
            }

            if (granted) {
                Toast.makeText(this, "All permissions granted! Responder is now active.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Permissions denied. Location requests will not work.", Toast.LENGTH_LONG).show();
            }


            checkPermissionsAndSetStatus();
        }
    }
}