package com.emsi.movieapp; // Ton package

import android.os.Bundle;
import android.widget.SearchView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.emsi.movieapp.api.RetrofitClient;
import com.emsi.movieapp.models.Movie;
import com.emsi.movieapp.models.MovieResponse;

import java.util.ArrayList;
import java.util.List;
import android.view.View;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.content.Intent;
import android.graphics.Bitmap;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.widget.Button;
import android.widget.ImageView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

public class MainActivity extends AppCompatActivity {

    private static final String API_KEY = "6ac1f90ae22e1030dde7f39e641cd83a";

    private RecyclerView recyclerView;
    private MovieAdapter adapter;
    private List<Movie> movieList;
    private SearchView searchView;
    private Button buttonMic, buttonCamera;
    private ImageView imageProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Lier les éléments du design (XML) au code (Java)
        recyclerView = findViewById(R.id.recyclerView);
        searchView = findViewById(R.id.searchView);

        // 2. Configurer le RecyclerView (Affichage en grille avec 2 colonnes)
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        // 3. Initialiser la liste et l'adaptateur
        movieList = new ArrayList<>();
        adapter = new MovieAdapter(this, movieList);
        recyclerView.setAdapter(adapter);
        buttonMic = findViewById(R.id.button_mic);
        buttonCamera = findViewById(R.id.button_camera);
        imageProfile = findViewById(R.id.image_profile);

        // Clic sur le bouton Micro
        buttonMic.setOnClickListener(v -> startVoiceSearch());

        // Clic sur le bouton Caméra
        buttonCamera.setOnClickListener(v -> startCamera());

        // 4. Charger les films populaires au démarrage
        fetchPopularMovies();

        // 5. Activer la barre de recherche
        setupSearchView();

    }

    // --- LE RÉCEPTEUR POUR LE MICRO ---
    private final ActivityResultLauncher<Intent> voiceSearchLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    // Récupère les mots que l'utilisateur a prononcés
                    ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    if (matches != null && !matches.isEmpty()) {
                        String spokenText = matches.get(0);
                        // Écrit le texte dans la barre de recherche et lance la recherche !
                        searchView.setQuery(spokenText, true);
                    }
                }
            }
    );

    // --- LE RÉCEPTEUR POUR LA CAMÉRA ---
    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    // Récupère la miniature de la photo
                    Bundle extras = result.getData().getExtras();
                    Bitmap imageBitmap = (Bitmap) extras.get("data");

                    // Affiche l'image et la rend visible
                    imageProfile.setImageBitmap(imageBitmap);
                    imageProfile.setVisibility(View.VISIBLE);
                }
            }
    );
    // --- Fonction pour récupérer les films populaires ---
    private void fetchPopularMovies() {
        RetrofitClient.getApi().getPopularMovies(API_KEY).enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    movieList.clear(); // On vide l'ancienne liste
                    movieList.addAll(response.body().getResults()); // On ajoute les nouveaux films
                    adapter.notifyDataSetChanged(); // On dit à l'interface de se rafraîchir
                }
            }

            @Override
            public void onFailure(Call<MovieResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Erreur de connexion", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- Fonction pour gérer la barre de recherche ---
    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // Quand l'utilisateur tape sur la touche "Rechercher" du clavier
                searchMovies(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Si l'utilisateur efface son texte (barre vide), on remet les films populaires
                if (newText.isEmpty()) {
                    fetchPopularMovies();
                }
                return false;
            }
        });
    }

    // --- Fonction pour chercher un film spécifique via l'API ---
    private void searchMovies(String query) {
        RetrofitClient.getApi().searchMovies(API_KEY, query).enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    movieList.clear();
                    movieList.addAll(response.body().getResults());
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<MovieResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Erreur lors de la recherche", Toast.LENGTH_SHORT).show();
            }
        });
    }
    // Lance la fenêtre d'écoute de Google
    private void startVoiceSearch() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Dites le nom d'un film...");
        try {
            voiceSearchLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, "La reconnaissance vocale n'est pas supportée sur cet appareil.", Toast.LENGTH_SHORT).show();
        }
    }

    // Lance l'appareil photo du téléphone
    private void startCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            cameraLauncher.launch(takePictureIntent);
        } catch (Exception e) {
            Toast.makeText(this, "Impossible d'ouvrir la caméra.", Toast.LENGTH_SHORT).show();
        }
    }
}