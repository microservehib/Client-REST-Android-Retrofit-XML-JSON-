package ma.projet.restclient;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import ma.projet.R;
import ma.projet.restclient.adapter.CompteAdapter;
import ma.projet.restclient.api.CompteService;
import ma.projet.restclient.config.RetrofitClient;
import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.entities.CompteList;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CompteAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new CompteAdapter(
                compte -> deleteCompte(compte),
                compte -> editCompte(compte)
        );
        recyclerView.setAdapter(adapter);

        loadComptes("JSON"); // Ou "XML"
    }

    private void loadComptes(String format) {
        CompteService service = RetrofitClient.getClient(format).create(CompteService.class);

        if ("JSON".equals(format)) {
            Call<List<Compte>> call = service.getAllCompteJson();
            call.enqueue(new Callback<List<Compte>>() {
                @Override
                public void onResponse(Call<List<Compte>> call, Response<List<Compte>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        adapter.updateData(response.body());
                    }
                }

                @Override
                public void onFailure(Call<List<Compte>> call, Throwable t) {
                    Toast.makeText(MainActivity.this, "Erreur: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        } else {
            Call<CompteList> call = service.getAllCompteXml();
            call.enqueue(new Callback<CompteList>() {
                @Override
                public void onResponse(Call<CompteList> call, Response<CompteList> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        adapter.updateData(response.body().getComptes());
                    }
                }

                @Override
                public void onFailure(Call<CompteList> call, Throwable t) {
                    Toast.makeText(MainActivity.this, "Erreur: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    private void deleteCompte(Compte compte) {
        Toast.makeText(this, "Supprimer: " + compte.getId(), Toast.LENGTH_SHORT).show();
        // Appel Retrofit pour supprimer
    }

    private void editCompte(Compte compte) {
        Toast.makeText(this, "Modifier: " + compte.getId(), Toast.LENGTH_SHORT).show();
        // Ouvrir dialog_add_compte.xml pour modifier
    }
}
