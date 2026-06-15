package com.lessons.codeguard.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.lessons.codeguard.R
import com.lessons.codeguard.data.Vulnerability
import com.lessons.codeguard.di.ServiceLocatorImpl
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val useCase = ServiceLocatorImpl.provideGetVulnerabilitiesUseCase()
        viewModel = MainViewModel(useCase)

        lifecycleScope.launch {
            viewModel.uiState.collect { vulnerabilities ->
                renderVulnerabilities(vulnerabilities)
            }
        }

        viewModel.loadResults()
    }

    private fun renderVulnerabilities(list: List<Vulnerability>) {
        // Логіка відображення карток на екрані
    }
}