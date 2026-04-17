package com.example.projetws;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.projetws.adapters.EtudiantAdapter;
import com.example.projetws.beans.Etudiant;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ListEtudiant extends AppCompatActivity implements EtudiantAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private Button btnAdd;
    private EtudiantAdapter adapter;
    private List<Etudiant> etudiants = new ArrayList<>();
    private RequestQueue requestQueue;
    private ProgressDialog progressDialog;

    private static final String loadUrl = "http://10.0.3.2/tp9/ws/loadEtudiant.php";
    private static final String updateUrl = "http://10.0.3.2/tp9/ws/updateEtudiant.php";
    private static final String deleteUrl = "http://10.0.3.2/tp9/ws/deleteEtudiant.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_etudiant);

        recyclerView = findViewById(R.id.recyclerView);
        btnAdd = findViewById(R.id.btnAdd);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EtudiantAdapter(etudiants, this);
        recyclerView.setAdapter(adapter);

        requestQueue = Volley.newRequestQueue(this);

        btnAdd.setOnClickListener(v -> startActivity(new Intent(ListEtudiant.this, AddEtudiant.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerEtudiants();
    }

    private void chargerEtudiants() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Chargement...");
        progressDialog.show();

        StringRequest request = new StringRequest(Request.Method.GET, loadUrl,
                response -> {
                    progressDialog.dismiss();
                    Log.d("LIST", response);
                    Type type = new TypeToken<Collection<Etudiant>>(){}.getType();
                    Collection<Etudiant> collection = new Gson().fromJson(response, type);
                    etudiants.clear();
                    etudiants.addAll(collection);
                    adapter.notifyDataSetChanged();
                },
                error -> {
                    if (progressDialog != null && progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                    String message = "Erreur réseau";
                    if (error.networkResponse != null) {
                        message = "Erreur " + error.networkResponse.statusCode;
                    } else if (error.getMessage() != null) {
                        message = error.getMessage();
                    }
                    Log.e("VOLLEY", "Erreur chargement : " + message);
                    Toast.makeText(this, "Impossible de charger la liste : " + message, Toast.LENGTH_SHORT).show();
                });
        requestQueue.add(request);
    }

    @Override
    public void onItemClick(Etudiant etudiant) {
        // Afficher dialogue avec options Modifier / Supprimer
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(etudiant.getNom() + " " + etudiant.getPrenom());
        builder.setItems(new String[]{"Modifier", "Supprimer"}, (dialog, which) -> {
            if (which == 0) {
                showModifyDialog(etudiant);
            } else {
                confirmDelete(etudiant);
            }
        });
        builder.show();
    }

    private void showModifyDialog(Etudiant etudiant) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_modify_etudiant, null);
        builder.setView(view);
        AlertDialog dialog = builder.create();

        EditText editNom = view.findViewById(R.id.editNom);
        EditText editPrenom = view.findViewById(R.id.editPrenom);
        Spinner editVille = view.findViewById(R.id.editVille);
        RadioGroup radioGroup = view.findViewById(R.id.radioSexeModif);
        RadioButton radioHomme = view.findViewById(R.id.mModif);
        RadioButton radioFemme = view.findViewById(R.id.fModif);
        Button btnSave = view.findViewById(R.id.btnSave);

        editNom.setText(etudiant.getNom());
        editPrenom.setText(etudiant.getPrenom());
        // Sélectionner la ville dans le spinner (à implémenter)
        String[] villes = getResources().getStringArray(R.array.villes);
        for (int i = 0; i < villes.length; i++) {
            if (villes[i].equals(etudiant.getVille())) {
                editVille.setSelection(i);
                break;
            }
        }
        if (etudiant.getSexe().equals("homme")) radioHomme.setChecked(true);
        else radioFemme.setChecked(true);

        btnSave.setOnClickListener(v -> {
            String newNom = editNom.getText().toString().trim();
            String newPrenom = editPrenom.getText().toString().trim();
            String newVille = editVille.getSelectedItem().toString();
            String newSexe = radioHomme.isChecked() ? "homme" : "femme";

            if (newNom.isEmpty() || newPrenom.isEmpty()) {
                Toast.makeText(ListEtudiant.this, "Champs requis", Toast.LENGTH_SHORT).show();
                return;
            }

            etudiant.setNom(newNom);
            etudiant.setPrenom(newPrenom);
            etudiant.setVille(newVille);
            etudiant.setSexe(newSexe);
            modifierEtudiant(etudiant, dialog);
        });
        dialog.show();
    }

    private void modifierEtudiant(Etudiant e, AlertDialog dialog) {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Modification...");
        progressDialog.show();

        StringRequest request = new StringRequest(Request.Method.POST, updateUrl,
                response -> {
                    progressDialog.dismiss();
                    dialog.dismiss();
                    Toast.makeText(ListEtudiant.this, "Modifié avec succès", Toast.LENGTH_SHORT).show();
                    chargerEtudiants(); // recharge
                },
                error -> {
                    progressDialog.dismiss();
                    Log.e("UPDATE", error.getMessage());
                    Toast.makeText(ListEtudiant.this, "Erreur modification", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(e.getId()));
                params.put("nom", e.getNom());
                params.put("prenom", e.getPrenom());
                params.put("ville", e.getVille());
                params.put("sexe", e.getSexe());
                return params;
            }
        };
        requestQueue.add(request);
    }

    private void confirmDelete(Etudiant e) {
        new AlertDialog.Builder(this)
                .setTitle("Suppression")
                .setMessage("Voulez-vous vraiment supprimer " + e.getNom() + " " + e.getPrenom() + " ?")
                .setPositiveButton("Oui", (dialog, which) -> supprimerEtudiant(e))
                .setNegativeButton("Non", null)
                .show();
    }

    private void supprimerEtudiant(Etudiant e) {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Suppression...");
        progressDialog.show();

        StringRequest request = new StringRequest(Request.Method.POST, deleteUrl,
                response -> {
                    progressDialog.dismiss();
                    Toast.makeText(ListEtudiant.this, "Supprimé avec succès", Toast.LENGTH_SHORT).show();
                    chargerEtudiants();
                },
                error -> {
                    progressDialog.dismiss();
                    Log.e("DELETE", error.getMessage());
                    Toast.makeText(ListEtudiant.this, "Erreur suppression", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(e.getId()));
                return params;
            }
        };
        requestQueue.add(request);
    }
}