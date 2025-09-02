package com.example.bb2

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Reference to the Bottom Navigation View
        bottomNavigationView = findViewById(R.id.bottom_navigation)

        // Setting up NavController with the FragmentContainerView
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.fragment_container) as NavHostFragment
        val navController = navHostFragment.navController

        // Set up BottomNavigationView with NavController
        bottomNavigationView.setupWithNavController(navController)

        // Set up item selection listener
        bottomNavigationView.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.home -> {
                    // Navigate to Home Fragment
                    navController.navigate(R.id.homeFragment)
                    true
                }
                R.id.profile -> {
                    // Navigate to Profile Fragment
                    navController.navigate(R.id.profileFragment)
                    true
                }
                R.id.booking -> {
                    // Directly navigate to Step1Fragment
                    navController.navigate(R.id.attentionFragment)
                    true
                }
                R.id.help -> {
                    // Navigate to a HelpFragment or HelpActivity as desired
                    navController.navigate(R.id.helpFragment)
                    true
                }
                else -> false
            }
        }
    }
}
