package com.example.locationmarker;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class MainActivity extends Activity {
    //Instance of DatabaseHelper class
    DatabaseHelper myDatabase;

    //Variables declares
    EditText editName, editNotes, editId;
    Button buttonAddData;
    Button buttonViewData;
    Button buttonUpdateData;
    Button buttonDeleteData;
    Button buttonDeleteAllData;

    private double distance = 0;
    private boolean running;
    private boolean wasRunning;
    private double previousLatitude, previousLongitude, previousAltitude;
    private boolean firstIteration;

    TextView textView_Long, textView_Lat;

    LocationManager locationManager;
    LocationListener locationListener = new MyLocationListener();  // The listener that responds to location updates.

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //Calls the constructor of DatabaseHelper class
        myDatabase = new DatabaseHelper(this);

        //Variables initialised
        editName = (EditText)findViewById(R.id.editText_Name);
        editNotes = (EditText)findViewById(R.id.editText_Notes);
        editId = (EditText)findViewById(R.id.editText_ID);
        buttonAddData = (Button)findViewById(R.id.Button_AddData);
        buttonViewData = (Button)findViewById(R.id.Button_ViewData);
        buttonUpdateData = (Button)findViewById(R.id.Button_UpdateData);
        buttonDeleteData = (Button)findViewById(R.id.Button_DeleteData);
        buttonDeleteAllData = (Button)findViewById(R.id.Button_DeleteAllData);

        AddData();
        ViewData();
        UpdateData();
        DeleteData();
        DeleteAllData();




        if (savedInstanceState != null) {
            distance = savedInstanceState.getDouble("distance");
            running = savedInstanceState.getBoolean("running");
            wasRunning = savedInstanceState.getBoolean("wasRunning");
            previousLatitude = savedInstanceState.getDouble("previousLatitude");
            previousLongitude = savedInstanceState.getDouble("previousLongitude");
            previousAltitude = savedInstanceState.getDouble("previousAltitude");
            firstIteration = savedInstanceState.getBoolean("firstIteration");
        }

        locationManager = (LocationManager) this.getSystemService(Context.LOCATION_SERVICE);  // Create the location manager.

        try {
            //locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 1000, 1, locationListener);
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 1, locationListener);  // Requesting a location broadcast every 1000ms and a minimum distance between locations of 1m.
        } catch (SecurityException e) {  // Checked exception (because the activity may not have been given persmission to use the GPS sensor).
            System.out.println(e.toString());
        }
        textView_Long = findViewById(R.id.textView_Long);
        textView_Lat = findViewById(R.id.textView_Lat);

        textView_Long.setText(String.valueOf(previousLongitude));
        textView_Lat.setText(String.valueOf(previousLatitude));

    }

    //Method to add data when pressed a button
    public void AddData() {
        buttonAddData.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        boolean isInserted = myDatabase.insertData(textView_Long.getText().toString(), textView_Lat.getText().toString(), editName.getText().toString(), editNotes.getText().toString() );
                        //Informs the user if the location record has been added or not
                        if(isInserted)
                            Toast.makeText(MainActivity.this, "Location added", Toast.LENGTH_LONG).show();
                        else
                            Toast.makeText(MainActivity.this, "Location not added", Toast.LENGTH_LONG).show();
                    }
                }
        );
    }

    //Method to view all data when pressed a button
    public void ViewData(){
        buttonViewData.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Cursor result = myDatabase.getAllData();
                        if(result.getCount() == 0){
                            // show message
                            showMessage("Error", "No location found");
                            return;
                        }
                        StringBuffer buffer = new StringBuffer();
                        while (result.moveToNext()) {
                            buffer.append("Id : "+ result.getString(0)+"\n");
                            buffer.append("Longitude : "+ result.getString(1)+"\n");
                            buffer.append("Latitude : "+ result.getString(2)+"\n");
                            buffer.append("Name : "+ result.getString(3)+"\n");
                            buffer.append("Notes : "+ result.getString(4)+"\n\n");
                        }
                        showMessage("Location Database", buffer.toString());
                    }
                }
        );
    }

    //Method updates data when pressed a button
    public void UpdateData(){
        buttonUpdateData.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        boolean isUpdated = myDatabase.updateData(editId.getText().toString(), editName.getText().toString(), editNotes.getText().toString());
                        //Informs the user whether the location record has been updated or not
                        if(isUpdated)
                            Toast.makeText(MainActivity.this, "Location updated", Toast.LENGTH_LONG).show();
                        else
                            Toast.makeText(MainActivity.this, "Location not updated", Toast.LENGTH_LONG).show();
                    }
                }
        );

    }

    //Method deletes a data record when pressed a button
    public void DeleteData(){
        buttonDeleteData.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Integer deletedRows = myDatabase.deleteData(editId.getText().toString());
                        //Informs the user whether the location record has been deleted or not
                        if(deletedRows > 0)
                            Toast.makeText(MainActivity.this, "Location deleted", Toast.LENGTH_LONG).show();
                        else
                            Toast.makeText(MainActivity.this, "Location not deleted", Toast.LENGTH_LONG).show();
                    }
                }
        );
    }

    //Method deletes all date records when pressed a button
    public void DeleteAllData(){
        buttonDeleteAllData.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        myDatabase.deleteAllData();
                        //Informs the user that all location records have been deleted from the databases
                        Toast.makeText(MainActivity.this, "All locations deleted", Toast.LENGTH_LONG).show();
                    }
                }
        );


    }

    public void showMessage(String title, String message){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(true);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.show();



    }











    // Inner class
    public class MyLocationListener implements LocationListener {

        @Override
        public void onLocationChanged(Location location) {
            /*
            // The code in this method will be run every time there is a location broadcast by the location manager.
            //if (running) {
            if (!firstIteration) {
                distance = distance + DistanceCalculator.distance(previousLatitude, location.getLatitude(), previousLongitude, location.getLongitude(), previousAltitude, location.getAltitude());

                final TextView TextView_distance = (TextView) findViewById(R.id.TextView_distance);
                TextView_distance.setText((int) Math.round(distance) + "m");
            } else {
                firstIteration = false;
            }

         */
            // Save the current location for the next iteration.
            previousLatitude = location.getLatitude();
            previousLongitude = location.getLongitude();
            previousAltitude = location.getAltitude();


            //}
            textView_Long.setText(String.valueOf(previousLongitude));
            textView_Lat.setText(String.valueOf(previousLatitude));

        }

        public void onStatusChanged(String provider, int status, Bundle extras) {}

        public void onProviderEnabled(String provider) {}

        public void onProviderDisabled(String provider) {}
    }

    @Override
    public void onSaveInstanceState(Bundle savedInstanceState) {
        savedInstanceState.putDouble("distance", distance);
        savedInstanceState.putBoolean("running", running);
        savedInstanceState.putBoolean("wasRunning", wasRunning);
        savedInstanceState.putDouble("previousLatitude", previousLatitude);
        savedInstanceState.putDouble("previousLongitude", previousLongitude);
        savedInstanceState.putDouble("previousAltitude", previousAltitude);
        savedInstanceState.putBoolean("firstIteration", firstIteration);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (wasRunning) {
            running = true;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        wasRunning = running;
        running = false;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        locationManager.removeUpdates(locationListener);
    }

    public void onClickStart(View view) {
        running = true;
        firstIteration = true;
    }

    public void onClickStop(View view) {
        running = false;
    }

/*
    public void onClickReset(View view) {
        running = false;
        distance = 0;
        final TextView TextView_distance = (TextView) findViewById(R.id.TextView_distance);
        TextView_distance.setText((int) Math.round(distance) + "m");
    }
*/
}