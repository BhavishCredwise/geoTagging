package com.example.geotagging;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;


public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_TAKE_PICTURE = 100;
    LocationManager locationManager;
    Location lastKnownLocation;
    TextView textView;
    Uri imageuri;
    String path;
    String lon,lat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        textView=findViewById(R.id.lat);
        textView.setText("Open camera");
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                !=PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission
                (this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Permission is not Granted", Toast.LENGTH_SHORT).show();
            return;
        }else {
            lastKnownLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            lat = String.valueOf(lastKnownLocation.getLatitude());
            lon = String.valueOf(lastKnownLocation.getLongitude());
        }

        textView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                Toast.makeText(MainActivity.this, "Opening Camera", Toast.LENGTH_SHORT).show();
                Uri imagePath = createImage();
                textView.append(path);
//                ExifInterface exif = null;
//                try {
//                    exif = new ExifInterface(path);
//                } catch (IOException e) {
//                    e.printStackTrace();
//                }
//                exif.setAttribute(ExifInterface.TAG_GPS_LATITUDE, String.valueOf(lastKnownLocation.getLatitude()));
//                exif.setAttribute(ExifInterface.TAG_GPS_LONGITUDE, String.valueOf(lastKnownLocation.getLongitude()));
//                try {
//                    exif.saveAttributes();
//                } catch (IOException e) {
//                    e.printStackTrace();
//                }
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT,imagePath);
                startActivityForResult(takePictureIntent, REQUEST_CODE_TAKE_PICTURE);

            }
        });
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(resultCode==RESULT_OK&&requestCode==REQUEST_CODE_TAKE_PICTURE){

            
        }
    }
    private Uri createImage() {

        Uri uri = null;
        ContentResolver resolver =getContentResolver();
        if(Build.VERSION.SDK_INT<=Build.VERSION_CODES.Q){
            uri = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        }else{
            uri= MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        }

        String imgName = String.valueOf(System.currentTimeMillis());
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME,imgName+ ".jpg");
        values.put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/"+"My Images");
        Uri finaluri = resolver.insert(uri,values);
        imageuri = finaluri;
        path = imageuri.getPath();
        return finaluri;
    }
}