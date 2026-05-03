package com.tuapp.registropersonas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PantallaRegistro()
        }
    }
}

val Verde = Color(0xFF2E7D32)
val VerdeSuave = Color(0xFFF1F8E9)
val VerdeBorde = Color(0xFFC8E6C9)
val VerdeTitulo = Color(0xFF1B5E20)

@Composable
fun PantallaRegistro() {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getDatabase(context).personaDao() }

    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }

    var listaPersonas by remember { mutableStateOf(dao.obtenerTodos()) }

    var mostrarDialogo by remember { mutableStateOf(false) }
    var personaSeleccionada by remember { mutableStateOf<Persona?>(null) }
    var mensajeSnackbar by remember { mutableStateOf("") }
    var mostrarSnackbar by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
    ) {
        Text(
            text = "Registro de Personas",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Verde
        )
        Text(
            text = "Base de datos local",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Nuevo Registro",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdeTitulo,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                CampoTexto(valor = nombre, onCambio = { nombre = it }, etiqueta = "Nombre *")
                Spacer(modifier = Modifier.height(8.dp))
                CampoTexto(valor = apellido, onCambio = { apellido = it }, etiqueta = "Apellido *")
                Spacer(modifier = Modifier.height(8.dp))
                CampoTexto(valor = correo, onCambio = { correo = it }, etiqueta = "Correo electrónico *")
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    CampoTexto(
                        valor = edad,
                        onCambio = { edad = it },
                        etiqueta = "Edad",
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    CampoTexto(
                        valor = telefono,
                        onCambio = { telefono = it },
                        etiqueta = "Teléfono",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (nombre.isBlank() || apellido.isBlank() || correo.isBlank()) {
                            mensajeSnackbar = "Nombre, Apellido y Correo son obligatorios"
                            mostrarSnackbar = true
                        } else {
                            val persona = Persona(
                                nombre = nombre,
                                apellido = apellido,
                                correo = correo,
                                edad = edad,
                                telefono = telefono
                            )
                            dao.insertar(persona)
                            listaPersonas = dao.obtenerTodos()
                            nombre = ""
                            apellido = ""
                            correo = ""
                            edad = ""
                            telefono = ""
                            mensajeSnackbar = "Registro guardado"
                            mostrarSnackbar = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Verde),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("✓  Guardar Registro", color = Color.White, fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        nombre = ""
                        apellido = ""
                        correo = ""
                        edad = ""
                        telefono = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Verde),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("✕  Limpiar campos", fontSize = 15.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Registros guardados",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(Color(0xFFF44336), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = listaPersonas.size.toString(),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (listaPersonas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Sin registros aún", color = Color.Gray)
            }
        } else {
            LazyColumn {
                items(listaPersonas) { persona ->
                    ItemPersona(persona = persona) {
                        personaSeleccionada = persona
                        mostrarDialogo = true
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }

    if (mostrarSnackbar) {
        LaunchedEffect(mensajeSnackbar) {
            kotlinx.coroutines.delay(2000)
            mostrarSnackbar = false
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 32.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF323232)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = mensajeSnackbar,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }

    if (mostrarDialogo && personaSeleccionada != null) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Eliminar registro") },
            text = { Text("¿Desea eliminar a ${personaSeleccionada!!.nombre} ${personaSeleccionada!!.apellido}?") },
            confirmButton = {
                TextButton(onClick = {
                    dao.eliminar(personaSeleccionada!!)
                    listaPersonas = dao.obtenerTodos()
                    mostrarDialogo = false
                }) {
                    Text("Sí", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) {
                    Text("No")
                }
            }
        )
    }
}

@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Verde,
            unfocusedBorderColor = VerdeBorde,
            focusedLabelColor = Verde,
            unfocusedContainerColor = VerdeSuave,
            focusedContainerColor = VerdeSuave
        ),
        singleLine = true
    )
}

@Composable
fun ItemPersona(persona: Persona, onEliminar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${persona.nombre} ${persona.apellido}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(text = persona.correo, fontSize = 13.sp, color = Color.Gray)
                if (persona.telefono.isNotBlank()) {
                    Text(text = persona.telefono, fontSize = 12.sp, color = Color.Gray)
                }
            }
            TextButton(onClick = onEliminar) {
                Text("Eliminar", color = Color.Red, fontSize = 13.sp)
            }
        }
    }
}