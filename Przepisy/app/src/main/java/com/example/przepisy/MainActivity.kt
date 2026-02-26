package com.example.przepisy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.przepisy.ui.theme.PrzepisyTheme


data class Przepis(
    val id: Int,
    val tytul: String,
    val skladniki: String,
    val instrukcja: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PrzepisyTheme {
                AppPrzepisy()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppPrzepisy() {

    var listaPrzepisow by remember { mutableStateOf(listOf(
        Przepis(1, "Jajecznica", "2 jajka, masło, sól", "Roztop masło, wbij jajka, smaż 3 minuty."),
        Przepis(2, "Kanapka z serem", "Chleb, masło, ser", "Posmaruj chleb masłem i połóż ser.")
    )) }

    var wybranyPrzepis by remember { mutableStateOf<Przepis?>(null) }
    var czyPokazacFormularz by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Moje Przepisy 🍳") },
                navigationIcon = {
                    if (wybranyPrzepis != null || czyPokazacFormularz) {
                        IconButton(onClick = {
                            wybranyPrzepis = null
                            czyPokazacFormularz = false
                        }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Wstecz")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (wybranyPrzepis == null && !czyPokazacFormularz) {
                FloatingActionButton(onClick = { czyPokazacFormularz = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Dodaj przepis")
                }
            }
        }
    ) { innerPadding ->
        Surface(modifier = Modifier.padding(innerPadding)) {
            when {
                czyPokazacFormularz -> {
                    FormularzDodawania(onDodaj = { nowy ->
                        listaPrzepisow = listaPrzepisow + nowy.copy(id = listaPrzepisow.size + 1)
                        czyPokazacFormularz = false
                    })
                }
                wybranyPrzepis != null -> {
                    WidokSzczegolow(wybranyPrzepis!!)
                }
                else -> {
                    ListaPrzepisow(listaPrzepisow, onKlikniecie = { wybranyPrzepis = it })
                }
            }
        }
    }
}

@Composable
fun ListaPrzepisow(przepisy: List<Przepis>, onKlikniecie: (Przepis) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        items(przepisy) { przepis ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                onClick = { onKlikniecie(przepis) }
            ) {
                Text(
                    text = przepis.tytul,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
    }
}

@Composable
fun WidokSzczegolow(przepis: Przepis) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(przepis.tytul, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Składniki:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(przepis.skladniki)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Instrukcja:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(przepis.instrukcja)
    }
}

@Composable
fun FormularzDodawania(onDodaj: (Przepis) -> Unit) {
    var tytul by remember { mutableStateOf("") }
    var skladniki by remember { mutableStateOf("") }
    var instrukcja by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        OutlinedTextField(value = tytul, onValueChange = { tytul = it }, label = { Text("Tytuł") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = skladniki, onValueChange = { skladniki = it }, label = { Text("Składniki") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = instrukcja, onValueChange = { instrukcja = it }, label = { Text("Instrukcja") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { if(tytul.isNotBlank()) onDodaj(Przepis(0, tytul, skladniki, instrukcja)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Zapisz przepis")
        }
    }
}