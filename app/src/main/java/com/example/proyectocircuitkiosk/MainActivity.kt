package com.example.proyectocircuitkiosk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.Coil
import coil.ImageLoader
import coil.util.DebugLogger
import com.example.proyectocircuitkiosk.data.AppDatabase
import com.example.proyectocircuitkiosk.data.ComponenteRepository
import com.example.proyectocircuitkiosk.ui.CatalogScreen
import com.example.proyectocircuitkiosk.ui.FormScreen
import com.example.proyectocircuitkiosk.ui.theme.ProyectoCircuitKioskTheme
import com.example.proyectocircuitkiosk.viewmodel.KioskViewModel
import com.example.proyectocircuitkiosk.ui.SplashScreen
import okhttp3.OkHttpClient

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Configura Coil con User-Agent para permitir descarga desde Wikimedia
        val imageLoader = ImageLoader.Builder(this)
            .logger(DebugLogger())
            .okHttpClient {
                OkHttpClient.Builder()
                    .addInterceptor { chain ->
                        val request = chain.request().newBuilder()
                            .header("User-Agent", "CircuitKioskApp/1.0 (Android; EducationalProject)")
                            .build()
                        chain.proceed(request)
                    }
                    .build()
            }
            .build()
        Coil.setImageLoader(imageLoader)

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = ComponenteRepository(database.componenteDao())

        setContent {
            ProyectoCircuitKioskTheme {
                val navController = rememberNavController()
                val kioskViewModel: KioskViewModel = viewModel(
                    factory = KioskViewModel.Factory(repository)
                )

                NavHost(navController = navController, startDestination = "splash") {
                    composable("splash") {
                        SplashScreen(
                            onSplashFinished = {
                                navController.navigate("catalogo") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("catalogo") {
                        CatalogScreen(
                            viewModel = kioskViewModel,
                            onNavegarAgregar = { navController.navigate("formulario/0") },
                            onNavegarEditar = { id -> navController.navigate("formulario/$id") }
                        )
                    }

                    composable(
                        route = "formulario/{componenteId}",
                        arguments = listOf(navArgument("componenteId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getLong("componenteId") ?: 0L
                        FormScreen(
                            viewModel = kioskViewModel,
                            componenteId = if (id == 0L) null else id,
                            onVolver = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}