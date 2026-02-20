package com.example.bluetoothapp;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;

import java.util.Set;

public class MainActivity extends Activity {

    private BluetoothAdapter bluetoothAdapter;
    private ArrayAdapter<String> deviceListAdapter;

    private static final int REQUEST_ENABLE_BT = 1;
    private static final int REQUEST_PERMISSION = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth not supported", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        Button btnEnable = findViewById(R.id.btnEnable);
        Button btnDiscoverable = findViewById(R.id.btnDiscoverable);
        Button btnDiscover = findViewById(R.id.btnDiscover);
        ListView listView = findViewById(R.id.listDevices);

        deviceListAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1);
        listView.setAdapter(deviceListAdapter);

        checkPermissions();

        btnEnable.setOnClickListener(v -> enableBluetooth());
        btnDiscoverable.setOnClickListener(v -> makeDiscoverable());
        btnDiscover.setOnClickListener(v -> discoverDevices());

        // Receiver
        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
        registerReceiver(receiver, filter);
    }

    // Enable Bluetooth
    private void enableBluetooth() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { // Android 12+
            if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(this,
                        "Bluetooth permission not granted",
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (!bluetoothAdapter.isEnabled()) {
            Intent intent =
                    new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(intent, REQUEST_ENABLE_BT);
        } else {
            Toast.makeText(this,
                    "Bluetooth already enabled",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Make device discoverable
    private void makeDiscoverable() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(this,
                        "Bluetooth permission not granted",
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Intent intent =
                new Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE);
        intent.putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 300);
        startActivity(intent);
    }


    // Discover nearby devices
    private void discoverDevices() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN)
                    != PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(this,
                        "Bluetooth scan permission not granted",
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }

        deviceListAdapter.clear();

        Set<BluetoothDevice> paired = bluetoothAdapter.getBondedDevices();
        for (BluetoothDevice device : paired) {
            deviceListAdapter.add("Paired:\n" +
                    device.getName() + "\n" + device.getAddress());
        }

        bluetoothAdapter.startDiscovery();
    }

    // Broadcast Receiver
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        public void onReceive(Context context, Intent intent) {
            if (BluetoothDevice.ACTION_FOUND.equals(intent.getAction())) {
                BluetoothDevice device =
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

                if (device != null) {
                    if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                        // TODO: Consider calling
                        //    ActivityCompat#requestPermissions
                        // here to request the missing permissions, and then overriding
                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                        //                                          int[] grantResults)
                        // to handle the case where the user grants the permission. See the documentation
                        // for ActivityCompat#requestPermissions for more details.
                        return;
                    }
                    deviceListAdapter.add(
                            device.getName() + "\n" + device.getAddress());
                }
            }
        }
    };

    // Runtime Permission
    private void checkPermissions() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { // Android 12+

            if (checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN)
                    != PackageManager.PERMISSION_GRANTED ||
                    checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                            != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{
                                Manifest.permission.BLUETOOTH_SCAN,
                                Manifest.permission.BLUETOOTH_CONNECT
                        },
                        101
                );
            }

        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) { // Android 6–11

            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                        102
                );
            }
        }
    }
    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            Toast.makeText(this,
                    "Permission granted",
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this,
                    "Permission denied. App will not work properly",
                    Toast.LENGTH_LONG).show();
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(receiver);
    }
}
