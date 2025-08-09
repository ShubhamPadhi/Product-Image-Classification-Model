package com.example.myapplication.helpers;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.R;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;

import android.Manifest;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import com.google.mlkit.vision.label.ImageLabeling;
public class ImageHelperActivity extends AppCompatActivity {

    private int REQUEST_PICK_IMAGE=1000;
    private int REQUEST_CAPTURE_IMAGE=1001;
    private ImageView inputImageView;
    private TextView outputTextView;

    private ImageLabeler imageLabeler;
    private File photoFile;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_image_helper);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        inputImageView=findViewById(R.id.imageViewInput);
        outputTextView=findViewById(R.id.textViewOutput);

        imageLabeler=ImageLabeling.getClient(new ImageLabelerOptions.Builder().setConfidenceThreshold(0.6f).build());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 0);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    public void onPickImage(View view){
      Intent intent=new Intent(Intent.ACTION_GET_CONTENT);
      intent.setType("image/*");

      startActivityForResult(intent,REQUEST_PICK_IMAGE);
    }
    public void onStartCamera(View view){
  photoFile=createPhotoFile();

  Uri fileUri= FileProvider.getUriForFile(this,"com.iago.fileprovider",photoFile);

  Intent intent =new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
  intent.putExtra(MediaStore.EXTRA_OUTPUT, fileUri);

startActivityForResult(intent,REQUEST_CAPTURE_IMAGE);
    }

    private File createPhotoFile(){
     File photoFileDir=new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES),"ML_IMAGE_HELPER");

     if(!photoFileDir.exists()){
         photoFileDir.mkdirs();
     }

     String name=new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
     File file=new File(photoFileDir.getPath()+File.separator + name);
     return file;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(resultCode==RESULT_OK){
            if(requestCode==REQUEST_PICK_IMAGE){
Uri uri=data.getData();
Bitmap bitmap=loadFromUri(uri);
inputImageView.setImageBitmap(bitmap);
runClassification(bitmap);
            }
        else if(requestCode==REQUEST_CAPTURE_IMAGE){
         Bitmap bitmap = BitmapFactory.decodeFile(photoFile.getAbsolutePath());
         inputImageView.setImageBitmap(bitmap);
         runClassification(bitmap);
        }
    }}
    private Bitmap loadFromUri(Uri uri){
        Bitmap bitmap=null;
        try{
       if( Build.VERSION.SDK_INT>Build.VERSION_CODES.O_MR1){
           ImageDecoder.Source source= ImageDecoder.createSource(getContentResolver(),uri);
           bitmap=ImageDecoder.decodeBitmap(source);
            }
       else{
           bitmap= MediaStore.Images.Media.getBitmap(getContentResolver(),uri);

       }
        }catch(IOException e){
            e.printStackTrace();
        }
        return bitmap;
    }

    protected void runClassification(Bitmap bitmap){
        InputImage inputImage= InputImage.fromBitmap(bitmap,0);
        imageLabeler.process(inputImage).addOnSuccessListener(new OnSuccessListener<List<ImageLabel>>() {
            @Override
            public void onSuccess(List<ImageLabel> imageLabels) {
                if(imageLabels.size()>0){
                   StringBuilder builder=new StringBuilder();
                   for(ImageLabel label: imageLabels){
                       builder.append(label.getText())
                               .append(" : ")
                               .append(label.getConfidence())
                               .append("\n");
                   }
                   outputTextView.setText(builder.toString());
                }else{
                    outputTextView.setText("Could not classify");
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
               e.printStackTrace();
            }
        });
    }

    protected TextView getOutputTextView(){
        return outputTextView;
    }

    protected ImageView getInputImageView(){
        return inputImageView;
    }
}