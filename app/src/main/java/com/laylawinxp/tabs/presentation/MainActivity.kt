package com.laylawinxp.tabs.presentation

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.laylawinxp.tabs.R
import com.laylawinxp.tabs.presentation.fragment.CameraFragment
import com.laylawinxp.tabs.presentation.fragment.EmailFragment

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        bottomNav.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_camera -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, CameraFragment())
                        .commit()
                    true
                }

                R.id.navigation_email -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, EmailFragment())
                        .commit()
                    true
                }

                else -> false
            }
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, CameraFragment())
                .commit()
            bottomNav.selectedItemId = R.id.navigation_camera
        }
    }
}