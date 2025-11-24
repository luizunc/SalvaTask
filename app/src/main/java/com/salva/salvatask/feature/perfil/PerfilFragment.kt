package com.salva.salvatask.feature.perfil

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.salva.salvatask.R
import com.salva.salvatask.core.navigation.NavigationManager
import com.salva.salvatask.data.repository.AutenticacaoRepository
import kotlinx.coroutines.launch

class PerfilFragment : Fragment() {
    
    private lateinit var imageAvatar: ImageView
    private lateinit var textNome: TextView
    
    private val autenticacaoRepository by lazy { AutenticacaoRepository() }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_perfil, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        imageAvatar = view.findViewById(R.id.imageAvatar)
        textNome = view.findViewById(R.id.textNome)
        
        // Carregar dados do usuário
        carregarDadosUsuario()
        
        // Configurar listeners
        view.findViewById<View>(R.id.itemEditarPerfil).setOnClickListener {
            val intent = Intent(requireContext(), EditarPerfilActivity::class.java)
            startActivity(intent)
        }
        
        view.findViewById<View>(R.id.itemConfiguracoes).setOnClickListener {
            val intent = Intent(requireContext(), ConfiguracoesActivity::class.java)
            startActivity(intent)
        }
        
        view.findViewById<View>(R.id.itemLogout).setOnClickListener {
            fazerLogout()
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Recarregar dados quando voltar para o fragment
        carregarDadosUsuario()
    }
    
    private fun carregarDadosUsuario() {
        val usuario = autenticacaoRepository.obterUsuarioAtual()
        
        usuario?.let {
            // Verificar se há nome no userMetadata
            val nomeUsuario = it.userMetadata?.get("nome_usuario") as? String
            val nomeExibido = if (!nomeUsuario.isNullOrBlank()) {
                nomeUsuario
            } else {
                it.email ?: "Usuário"
            }
            
            textNome.text = nomeExibido
        } ?: run {
            textNome.text = "Usuário"
        }
    }
    
    
    private fun fazerLogout() {
        lifecycleScope.launch {
            val resultado = autenticacaoRepository.fazerLogout()
            
            resultado.fold(
                onSuccess = {
                    NavigationManager.navigateToLogin(requireContext())
                    requireActivity().finish()
                },
                onFailure = { erro ->
                    Toast.makeText(
                        requireContext(),
                        "Erro ao fazer logout: ${erro.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }
}

