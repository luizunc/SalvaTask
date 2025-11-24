package com.salva.salvatask

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.salva.salvatask.core.navigation.NavigationManager
import com.salva.salvatask.feature.homepage.HomeFragment
import com.salva.salvatask.feature.inbox.InboxFragment
import com.salva.salvatask.feature.perfil.PerfilFragment
import com.salva.salvatask.feature.tarefas.TarefasFragment

class MainActivity : AppCompatActivity() {
    
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var fabAddTask: FloatingActionButton
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        bottomNavigation = findViewById(R.id.bottomNavigation)
        fabAddTask = findViewById(R.id.fabAddTask)
        
        // Carregar fragment inicial
        if (savedInstanceState == null) {
            carregarFragment(HomeFragment())
            bottomNavigation.selectedItemId = R.id.nav_home
        }
        
        // Configurar navegação
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    carregarFragment(HomeFragment())
                    true
                }
                R.id.nav_tarefas -> {
                    carregarFragment(TarefasFragment())
                    true
                }
                R.id.nav_inbox -> {
                    carregarFragment(InboxFragment())
                    true
                }
                R.id.nav_perfil -> {
                    carregarFragment(PerfilFragment())
                    true
                }
                else -> false
            }
        }
        
        // Configurar FAB
        fabAddTask.setOnClickListener {
            NavigationManager.navigateToCreateTask(this)
        }
    }
    
    private fun carregarFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}

