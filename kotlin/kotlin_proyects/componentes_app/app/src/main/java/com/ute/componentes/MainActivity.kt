// MainActivity.kt
package com.ute.componentes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.ute.componentes.ui.components.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                //EjercicioBasicoTextField()
                //EjercicioTrapecio()
                //EjercicioBasicoTextFieldConteo()
                //ConteoConBoton()
                //EjercicioDescuentoCompra()
                // EjercicioBasicoTextFieldFizzBuzz()
                // EjercicioBasicoCardScreen()
                // EjercicioBasicoNavigationBar()
                // EjercicioBasicoDialog()
                // ◀ CAMBIA AQUÍ para probar cada paso:
                // Paso01_TextFieldScreen()
                // Paso02_CardScreen()
                // EjercicioBasicoLazyColumn()
                // Paso03_LazyColumnScreen()
                // EjercicioBasicoScaffold()
                // Paso04_ScaffoldScreen()
                // Paso05_NavBarScreen()
                Paso06_DialogosScreen()   // ← paso activo
                // MP LigaPro:
                // MpEjercicioBasicoTextField()
                // MpEjercicioBasicoTextFieldConteo()
                // MpConteoConBoton()
                // MpEjercicioBasicoTextFieldFizzBuzz()
                // MpEjercicioTrapecio()
                // MpCalculadoraCompra()
                // MpPaso01_TextFieldScreen()
                // MpEjercicioBasicoCardScreen()
                // MpPaso02_CardScreen()
                // MpEjercicioBasicoLazyColumn()
                // MpPaso03_LazyColumnScreen()
                // MpEjercicioBasicoScaffold()
                // MpPaso04_ScaffoldScreen()
                // MpEjercicioBasicoNavigationBar()
                // MpPaso05_NavBarScreen()
                // MpEjercicioBasicoDialog()
                // MpPaso06_DialogosScreen()
            }
        }
    }
}