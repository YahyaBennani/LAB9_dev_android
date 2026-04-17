package com.example.projetws;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.projetws.beans.Etudiant;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class AddEtudiant extends AppCompatActivity implements View.OnClickListener {

    private EditText nom, prenom;
    private Spinner ville;
    private RadioGroup radioSexe;
    private RadioButton m, f;
    private Button add, btnToList;
    private RequestQueue requestQueue;
    private ProgressDialog progressDialog;

    private static final String insertUrl = "http://10.0.3.2/tp9/ws/createEtudiant.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_etudiant);

        nom = findViewById(R.id.nom);
        prenom = findViewById(R.id.prenom);
        ville = findViewById(R.id.ville);
        radioSexe = findViewById(R.id.radioSexe);
        m = findViewById(R.id.m);
        f = findViewById(R.id.f);
        add = findViewById(R.id.add);
        btnToList = findViewById(R.id.btnToList);

        requestQueue = Volley.newRequestQueue(this);
        add.setOnClickListener(this);
        btnToList.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if (v == add) {
            envoyerEtudiant();
        } else if (v == btnToList) {
            finish(); // retour à la liste si on vient de là
            // ou démarrer ListEtudiant
            // startActivity(new Intent(this, ListEtudiant.class));
        }
    }

    private void envoyerEtudiant() {
        String sexe = (m.isChecked() ? "homme" : "femme");
        final String nomStr = nom.getText().toString().trim();
        final String prenomStr = prenom.getText().toString().trim();
        final String villeStr = ville.getSelectedItem().toString();

        if (nomStr.isEmpty() || prenomStr.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Ajout en cours...");
        progressDialog.show();

        StringRequest request = new StringRequest(Request.Method.POST, insertUrl,
                response -> {
                    progressDialog.dismiss();
                    Log.d("RESPONSE", response);
                    Type type = new TypeToken<Collection<Etudiant>>(){}.getType();
                    Collection<Etudiant> etudiants = new Gson().fromJson(response, type);
                    for (Etudiant e : etudiants) {
                        Log.d("ETUDIANT", e.toString());
                    }
                    Toast.makeText(AddEtudiant.this, "Étudiant ajouté avec succès", Toast.LENGTH_SHORT).show();
                    nom.setText("");
                    prenom.setText("");
                    radioSexe.clearCheck();
                    ville.setSelection(0);
                },
                error -> {
                    progressDialog.dismiss();
                    Log.e("VOLLEY", "Erreur : " + error.getMessage());
                    Toast.makeText(AddEtudiant.this, "Erreur réseau", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("nom", nomStr);
                params.put("prenom", prenomStr);
                params.put("ville", villeStr);
                params.put("sexe", sexe);
                return params;
            }
        };
        requestQueue.add(request);
    }
}