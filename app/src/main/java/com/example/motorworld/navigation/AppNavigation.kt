package com.example.motorworld.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.motorworld.model.Circuito
import com.example.motorworld.repository.AuthRepository
import com.example.motorworld.repository.CircuitoRepository
import com.example.motorworld.screens.*
import com.example.motorworld.ui.theme.AmarilloSol
import com.example.motorworld.ui.theme.GrisPlata
import com.example.motorworld.ui.theme.MoradoNeon
import com.example.motorworld.ui.theme.amarilloTema
import com.example.motorworld.ui.theme.moradoTema
import kotlinx.coroutines.launch

private data class ItemNavegacion(
    val titulo: String,
    val ruta: String,
    val icono: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authRepository = remember { AuthRepository() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val destinoInicial = remember {
        if (authRepository.obtenerUsuarioActual() != null) {
            Routes.Home.route
        } else {
            Routes.Splash.route
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route

    val itemsNavegacion = listOf(
        ItemNavegacion("Inicio", Routes.Home.route, Icons.Default.Home),
        ItemNavegacion("Circuitos", Routes.Lista.route, Icons.Default.EmojiEvents),
        ItemNavegacion("Favoritos", Routes.Favoritos.route, Icons.Default.Favorite),
        ItemNavegacion("Alertas", Routes.Alertas.route, Icons.Default.Notifications),
        ItemNavegacion("Perfil", Routes.Perfil.route, Icons.Default.Person)
    )

    val rutasPrincipales = itemsNavegacion.map { it.ruta }
    val esPantallaPrincipal = rutaActual in rutasPrincipales
    val esPantallaDetalle = rutaActual == Routes.Detalle.route
    val mostrarBarras = esPantallaPrincipal || esPantallaDetalle

    val tituloTopBar = when (rutaActual) {
        Routes.Home.route -> "MotorWorld · Inicio"
        Routes.Lista.route -> "Circuitos"
        Routes.Favoritos.route -> "Favoritos"
        Routes.Alertas.route -> "Alertas"
        Routes.Perfil.route -> "Perfil de Usuario"
        Routes.Detalle.route -> "Detalle del Circuito"
        else -> "MotorWorld"
    }

    var menuDesplegableAbierto by remember { mutableStateOf(false) }

    val circuitos = CircuitoRepository.getCircuitos()
    var mostrarDialogCrear by remember { mutableStateOf(false) }
    var mostrarDialogEditar by remember { mutableStateOf(false) }
    var circuitoEditar by remember { mutableStateOf<Circuito?>(null) }
    var mostrarDialogEliminar by remember { mutableStateOf(false) }
    var circuitoEliminar by remember { mutableStateOf<Circuito?>(null) }

    val navegarAPestana: (String) -> Unit = { rutaDestino ->
        if (rutaActual != rutaDestino) {
            navController.navigate(rutaDestino) {
                popUpTo(Routes.Home.route) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val cerrarSesionYVoler: () -> Unit = {
        authRepository.cerrarSesion()
        navController.navigate(Routes.Bienvenida.route) {
            popUpTo(0) { inclusive = true }
        }
    }

    if (mostrarDialogCrear) {
        CircuitoDialog(
            circuito = null,
            onDismiss = { mostrarDialogCrear = false },
            onGuardar = { nuevoCircuito ->
                CircuitoRepository.addCircuito(nuevoCircuito)
                mostrarDialogCrear = false
            }
        )
    }

    if (mostrarDialogEditar && circuitoEditar != null) {
        CircuitoDialog(
            circuito = circuitoEditar,
            onDismiss = { mostrarDialogEditar = false },
            onGuardar = { circuitoActualizado ->
                CircuitoRepository.updateCircuito(circuitoActualizado)
                mostrarDialogEditar = false
            }
        )
    }

    if (mostrarDialogEliminar && circuitoEliminar != null) {
        AlertDialog(
            onDismissRequest = { mostrarDialogEliminar = false },
            title = { Text("Eliminar circuito") },
            text = { Text("¿Deseas eliminar ${circuitoEliminar!!.nombre}?") },
            confirmButton = {
                Button(
                    onClick = {
                        CircuitoRepository.deleteCircuito(circuitoEliminar!!)
                        mostrarDialogEliminar = false
                        navController.popBackStack()
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                Button(
                    onClick = { mostrarDialogEliminar = false }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = esPantallaPrincipal,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "MOTORWORLD",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
                Text(
                    text = authRepository.obtenerUsuarioActual()?.email ?: "Modo Invitado",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                itemsNavegacion.forEach { item ->
                    NavigationDrawerItem(
                        icon = { Icon(item.icono, contentDescription = null) },
                        label = { Text(item.titulo) },
                        selected = rutaActual == item.ruta,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navegarAPestana(item.ruta)
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                NavigationDrawerItem(
                    icon = {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    },
                    label = {
                        Text(
                            text = "Cerrar sesión",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        cerrarSesionYVoler()
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                if (mostrarBarras) {
                    TopAppBar(
                        title = {
                            Text(
                                text = tituloTopBar,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.primary,
                            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                            actionIconContentColor = MaterialTheme.colorScheme.secondary
                        ),
                        navigationIcon = {
                            if (esPantallaDetalle) {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Volver atrás"
                                    )
                                }
                            } else {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(
                                        imageVector = Icons.Default.Menu,
                                        contentDescription = "Abrir menú"
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(onClick = { mostrarDialogCrear = true }) {
                                Icon(
                                    imageVector = Icons.Default.AddCircleOutline,
                                    contentDescription = "Nuevo circuito"
                                )
                            }
                            Box {
                                IconButton(onClick = { menuDesplegableAbierto = true }) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "Más opciones"
                                    )
                                }
                                DropdownMenu(
                                    expanded = menuDesplegableAbierto,
                                    onDismissRequest = { menuDesplegableAbierto = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Mi Perfil") },
                                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                        onClick = {
                                            menuDesplegableAbierto = false
                                            navegarAPestana(Routes.Perfil.route)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Avisos y Alertas") },
                                        leadingIcon = { Icon(Icons.Default.Notifications, contentDescription = null) },
                                        onClick = {
                                            menuDesplegableAbierto = false
                                            navegarAPestana(Routes.Alertas.route)
                                        }
                                    )
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "Cerrar sesión",
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                Icons.AutoMirrored.Filled.Logout,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        },
                                        onClick = {
                                            menuDesplegableAbierto = false
                                            cerrarSesionYVoler()
                                        }
                                    )
                                }
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (esPantallaPrincipal) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        val colorAmarillo = amarilloTema()
                        val colorMorado = moradoTema()
                        val colorVerdeInactivo = MaterialTheme.colorScheme.primary

                        itemsNavegacion.forEach { item ->
                            val colorSeleccionado = when (item.ruta) {
                                Routes.Favoritos.route -> colorAmarillo
                                Routes.Perfil.route -> colorMorado
                                else -> MaterialTheme.colorScheme.secondary
                            }
                            NavigationBarItem(
                                selected = rutaActual == item.ruta,
                                onClick = { navegarAPestana(item.ruta) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = colorSeleccionado,
                                    selectedTextColor = colorSeleccionado,
                                    indicatorColor = colorSeleccionado.copy(alpha = 0.18f),
                                    unselectedIconColor = colorVerdeInactivo,
                                    unselectedTextColor = colorVerdeInactivo
                                ),
                                icon = {
                                    Icon(
                                        imageVector = item.icono,
                                        contentDescription = item.titulo
                                    )
                                },
                                label = { Text(item.titulo) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = destinoInicial,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(route = Routes.Splash.route) {
                    SplashScreen(
                        onEntrarClick = {
                            navController.navigate(Routes.Bienvenida.route)
                        }
                    )
                }
                composable(route = Routes.Bienvenida.route) {
                    BienvenidaScreen(
                        onIniciarSesionClick = {
                            navController.navigate(Routes.Login.route)
                        },
                        onRegistroClick = {
                            navController.navigate(Routes.Registro.route)
                        },
                        onInvitadoClick = {
                            navController.navigate(Routes.Home.route) {
                                popUpTo(Routes.Splash.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(route = Routes.Login.route) {
                    LoginScreen(
                        authRepository = authRepository,
                        onLoginExito = {
                            navController.navigate(Routes.Home.route) {
                                popUpTo(Routes.Splash.route) { inclusive = true }
                            }
                        },
                        onIrARegistro = {
                            navController.navigate(Routes.Registro.route)
                        },
                        onIrARecuperarPassword = {
                            navController.navigate(Routes.RecuperarPassword.route)
                        }
                    )
                }
                composable(route = Routes.Registro.route) {
                    RegistroScreen(
                        authRepository = authRepository,
                        onRegistroExito = {
                            navController.navigate(Routes.Home.route) {
                                popUpTo(Routes.Splash.route) { inclusive = true }
                            }
                        },
                        onVolverALogin = {
                            navController.navigate(Routes.Login.route) {
                                popUpTo(Routes.Bienvenida.route)
                            }
                        }
                    )
                }
                composable(route = Routes.RecuperarPassword.route) {
                    RecuperarPasswordScreen(
                        authRepository = authRepository,
                        onVolverALogin = {
                            navController.popBackStack()
                        }
                    )
                }
                composable(route = Routes.Home.route) {
                    HomeScreen(
                        emailUsuario = authRepository.obtenerUsuarioActual()?.email,
                        alertaUltimaHora = null,
                        onVerCircuitosClick = { navegarAPestana(Routes.Lista.route) },
                        onVerFavoritosClick = { navegarAPestana(Routes.Favoritos.route) },
                        onVerPerfilClick = { navegarAPestana(Routes.Perfil.route) }
                    )
                }
                composable(route = Routes.Lista.route) {
                    ListaScreen(
                        circuitos = circuitos,
                        onCircuitoClick = { circuito ->
                            navController.navigate("detalle/${circuito.id}")
                        },
                        onCrearCircuito = {
                            mostrarDialogCrear = true
                        }
                    )
                }
                composable(route = Routes.Favoritos.route) {
                    FavoritosScreen(
                        onExplorarCircuitos = { navegarAPestana(Routes.Lista.route) }
                    )
                }
                composable(route = Routes.Alertas.route) {
                    AlertasScreen()
                }
                composable(route = Routes.Perfil.route) {
                    PerfilScreen(
                        emailUsuario = authRepository.obtenerUsuarioActual()?.email,
                        onCerrarSesionClick = cerrarSesionYVoler
                    )
                }
                composable(route = Routes.Detalle.route) { backStackEntry ->
                    val id = backStackEntry.arguments
                        ?.getString("id")
                        ?.toLong()
                    val circuito = circuitos.firstOrNull { it.id == id }
                    if (circuito != null) {
                        DetallesScreen(
                            circuito = circuito,
                            onVolver = {
                                navController.popBackStack()
                            },
                            onEditar = {
                                circuitoEditar = circuito
                                mostrarDialogEditar = true
                            },
                            onEliminar = {
                                circuitoEliminar = circuito
                                mostrarDialogEliminar = true
                            }
                        )
                    }
                }
            }
        }
    }
}