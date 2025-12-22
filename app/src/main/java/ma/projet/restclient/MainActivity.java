package ma.projet.restclient;

import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import ma.projet.R;
import ma.projet.restclient.adapter.CompteAdapter;
import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.repository.CompteRepository;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements CompteAdapter.OnItemClickListener {
    private RecyclerView recyclerView;
    private CompteAdapter adapter;
    private RadioGroup formatGroup;
    private FloatingActionButton addCompteButton;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initUI();
        configureRecyclerView();
        configureFormatToggle();
        configureFab();
        
        // Load initial data in JSON format
        fetchAccounts("JSON");
    }
    
    /**
     * Initialize User Interface components.
     */
    private void initUI() {
        recyclerView = findViewById(R.id.recyclerView);
        formatGroup = findViewById(R.id.formatGroup);
        addCompteButton = findViewById(R.id.fabAdd);
    }
    
    /**
     * Configure the RecyclerView with its adapter and layout manager.
     */
    private void configureRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CompteAdapter(this);
        recyclerView.setAdapter(adapter);
    }
    
    private void configureFormatToggle() {
        formatGroup.setOnCheckedChangeListener((group, checkedId) -> {
            // Switch between JSON and XML formats
            String format = (checkedId == R.id.radioJson) ? "JSON" : "XML";
            fetchAccounts(format);
        });
    }
    
    private void configureFab() {
        addCompteButton.setOnClickListener(v -> displayAddDialog());
    }
    
    private void displayAddDialog() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(MainActivity.this);
        View view = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);
        
        EditText etSolde = view.findViewById(R.id.etSolde);
        RadioGroup typeGroup = view.findViewById(R.id.typeGroup);
        
        dialogBuilder.setView(view)
            .setTitle("Nouveau Compte")
            .setPositiveButton("Enregistrer", (dialog, which) -> {
                String soldeStr = etSolde.getText().toString();
                String type = (typeGroup.getCheckedRadioButtonId() == R.id.radioCourant)
                    ? "COURANT" : "EPARGNE";
                
                if (!soldeStr.isEmpty()) {
                     Compte newCompte = new Compte(null, Double.parseDouble(soldeStr), type, getCurrentDateFormatted());
                     executeAccountCreation(newCompte);
                }
            })
            .setNegativeButton("Annuler", null);
        
        dialogBuilder.create().show();
    }
    
    private String getCurrentDateFormatted() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        return formatter.format(calendar.getTime());
    }
    
    private void executeAccountCreation(Compte compte) {
        CompteRepository repo = new CompteRepository("JSON");
        repo.addCompte(compte, new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> call, Response<Compte> response) {
                if (response.isSuccessful()) {
                    showToast("Succès: Compte créé");
                    fetchAccounts("JSON");
                }
            }
            
            @Override
            public void onFailure(Call<Compte> call, Throwable t) {
                showToast("Erreur création");
            }
        });
    }
    
    
    private void fetchAccounts(String format) {
        CompteRepository repo = new CompteRepository(format);
        repo.getAllCompte(new Callback<List<Compte>>() {
            @Override
            public void onResponse(Call<List<Compte>> call, Response<List<Compte>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Compte> data = response.body();
                    runOnUiThread(() -> adapter.updateData(data));
                }
            }
            
            @Override
            public void onFailure(Call<List<Compte>> call, Throwable t) {
                showToast("Echec récupération: " + t.getMessage());
            }
        });
    }
    
    @Override
    public void onUpdateClick(Compte compte) {
        displayUpdateDialog(compte);
    }
    
    private void displayUpdateDialog(Compte compte) {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);
        
        EditText etSolde = dialogView.findViewById(R.id.etSolde);
        RadioGroup typeGroup = dialogView.findViewById(R.id.typeGroup);
        
        etSolde.setText(String.valueOf(compte.getSolde()));
        
        // Handle selection based on type
        if ("COURANT".equalsIgnoreCase(compte.getType())) {
            typeGroup.check(R.id.radioCourant);
        } else {
            typeGroup.check(R.id.radioEpargne);
        }
        
        builder.setView(dialogView)
            .setTitle("Mise à jour Compte")
            .setPositiveButton("Valider", (dialog, which) -> {
                String solde = etSolde.getText().toString();
                String type = (typeGroup.getCheckedRadioButtonId() == R.id.radioCourant)
                    ? "COURANT" : "EPARGNE";
                
                compte.setSolde(Double.parseDouble(solde));
                compte.setType(type);
                executeAccountUpdate(compte);
            })
            .setNegativeButton("Annuler", null);
        
        builder.create().show();
    }
    
    private void executeAccountUpdate(Compte compte) {
        CompteRepository repo = new CompteRepository("JSON");
        repo.updateCompte(compte.getId(), compte, new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> call, Response<Compte> response) {
                if (response.isSuccessful()) {
                    showToast("Mise à jour réussie");
                    fetchAccounts("JSON");
                }
            }
            
            @Override
            public void onFailure(Call<Compte> call, Throwable t) {
                showToast("Echec mise à jour");
            }
        });
    }
    
    @Override
    public void onDeleteClick(Compte compte) {
        displayDeleteConfirm(compte);
    }
    
    private void displayDeleteConfirm(Compte compte) {
        new AlertDialog.Builder(this)
            .setTitle("Suppression")
            .setMessage("Êtes-vous sûr de vouloir supprimer ce compte ?")
            .setPositiveButton("Confirmer", (dialog, which) -> executeAccountDeletion(compte))
            .setNegativeButton("Annuler", null)
            .show();
    }
    
    private void executeAccountDeletion(Compte compte) {
        CompteRepository repo = new CompteRepository("JSON");
        repo.deleteCompte(compte.getId(), new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    showToast("Suppression terminée");
                    fetchAccounts("JSON");
                }
            }
            
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showToast("Erreur suppression");
            }
        });
    }
    
    private void showToast(String message) {
        runOnUiThread(() -> Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show());
    }
}