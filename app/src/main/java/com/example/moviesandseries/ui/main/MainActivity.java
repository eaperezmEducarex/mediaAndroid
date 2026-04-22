package com.example.moviesandseries.ui.main;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.moviesandseries.R;
import com.example.moviesandseries.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavController navController;
    private AppBarConfiguration appBarConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        // 1. Obtener NavController de forma segura
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();

            // 2. Configurar AppBar
            appBarConfiguration = new AppBarConfiguration.Builder(
                    R.id.watchlistFragment,
                    R.id.exploreFragment,
                    R.id.followsFragment
            ).build();

            // 3. Vincular Toolbar
            NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

            // 4. Vincular BottomNavigationView
            if (binding.bottomNavigationView != null) {
                NavigationUI.setupWithNavController(binding.bottomNavigationView, navController);
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.settingsFragment) {
            try {
                navController.navigate(R.id.settingsFragment);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return true;
        }

        // Para el resto de opciones (como la flecha de volver), usamos la lógica estándar
        return NavigationUI.onNavDestinationSelected(item, navController)
                || super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        if (navController != null) {
            return NavigationUI.navigateUp(navController, appBarConfiguration)
                    || super.onSupportNavigateUp();
        }
        return super.onSupportNavigateUp();
    }
}