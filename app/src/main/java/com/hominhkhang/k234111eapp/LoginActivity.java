package com.hominhkhang.k234111eapp;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {

    /*
    declare all view as variables
    * */
    EditText edtUserName;
    EditText edtPasword;
    TextView txtMessage;
    CheckBox chkSaveInfor;
    String shared_pref_key="LoginInfor";

    RadioButton radAdmin,radEmployee;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        addViews();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void addViews() {
        edtUserName=findViewById(R.id.edtUserName);
        edtPasword=findViewById(R.id.edtPasword);
        txtMessage=findViewById(R.id.txtMessage);
        chkSaveInfor=findViewById(R.id.chkSaveInfor);
        radAdmin=findViewById(R.id.radAdmin);
        radEmployee=findViewById(R.id.radEmployee);
    }

    public void loginSystem(View view) {
        String username=edtUserName.getText().toString();
        String password=edtPasword.getText().toString();
        boolean saved=false;
        if(chkSaveInfor.isChecked())
            saved=true;
        if(username.equalsIgnoreCase("admin") &&
            password.equals("123"))
        {
            txtMessage.setText(getString(R.string.str_login_success));

            //Save login information:
            SharedPreferences preferences=getSharedPreferences(shared_pref_key,MODE_PRIVATE);
            SharedPreferences.Editor editor=preferences.edit();
            editor.putString("UserName",username);
            editor.putString("Password",password);
            editor.putBoolean("Saved",saved);
            editor.commit();
            if (radAdmin.isChecked()) {
                Intent intent=new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
            }
            else {
                Intent intent=new Intent(LoginActivity.this, EmployeeManagementActivity.class);
                startActivity(intent);
            }

        }
        else
        {
            txtMessage.setText(getString(R.string.str_login_failed));
        }
    }

    public void exitSystem(View view) {
        AlertDialog.Builder builder=new AlertDialog.Builder(LoginActivity.this);
        builder.setTitle("Confirm exit");
        builder.setMessage("Are you sure you want to exit?");
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                finish();
            }
        });
        builder.setNegativeButton("NO", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        AlertDialog dialog=builder.create();
        dialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences preferences=getSharedPreferences(shared_pref_key,MODE_PRIVATE);
        String username=preferences.getString("UserName","");
        String password=preferences.getString("Password","");
        boolean saved=preferences.getBoolean("Saved",false);
        if(saved==true)
        {
            edtUserName.setText(username);
            edtPasword.setText(password);
        }
        chkSaveInfor.setChecked(saved);
    }
}