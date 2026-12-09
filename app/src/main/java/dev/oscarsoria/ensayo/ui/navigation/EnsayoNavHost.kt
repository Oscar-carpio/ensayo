package dev.oscarsoria.ensayo.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.oscarsoria.ensayo.R
import dev.oscarsoria.ensayo.ui.acordes.AcordesScreen
import dev.oscarsoria.ensayo.ui.acordes.ChordInstrument
import dev.oscarsoria.ensayo.ui.afinador.AfinadorScreen
import dev.oscarsoria.ensayo.ui.cancion.CancionScreen
import dev.oscarsoria.ensayo.ui.compartido.CompartidoScreen
import dev.oscarsoria.ensayo.ui.cuenta.CuentaScreen
import dev.oscarsoria.ensayo.ui.directo.DirectoScreen
import dev.oscarsoria.ensayo.ui.editor.EditorScreen
import dev.oscarsoria.ensayo.ui.herramientas.Herramienta
import dev.oscarsoria.ensayo.ui.herramientas.HerramientasScreen
import dev.oscarsoria.ensayo.ui.inicio.InicioScreen
import dev.oscarsoria.ensayo.ui.musicos.MusicosScreen
import dev.oscarsoria.ensayo.ui.repertorio.RepertorioScreen
import dev.oscarsoria.ensayo.ui.setlist.SetlistDetailScreen
import dev.oscarsoria.ensayo.ui.setlists.SetlistsScreen
import kotlinx.serialization.Serializable

@Serializable
object InicioRoute

@Serializable
object RepertorioRoute

@Serializable
object SetlistsRoute

@Serializable
data class SetlistDetailRoute(val id: String)

// sharedSetlistId != null: la canción es de un setlist que me compartieron (solo lectura)
@Serializable
data class CancionRoute(val id: String, val sharedSetlistId: String? = null)

// Pantalla para compartir uno de MIS setlists con otros músicos
@Serializable
data class MusicosRoute(val setlistId: String, val name: String)

// Un setlist que me han compartido
@Serializable
data class CompartidoRoute(val id: String)

@Serializable
data class EditorRoute(val id: String? = null)

@Serializable
data class DirectoRoute(
    val id: String,
    val semitones: Int = 0,
    val setlistId: String? = null,
    // true = setlistId es de un setlist compartido conmigo
    val shared: Boolean = false
)

@Serializable
object HerramientasRoute

@Serializable
object AcordesRoute

@Serializable
object AcordesPianoRoute

@Serializable
object AfinadorRoute

@Serializable
object CuentaRoute

@Composable
fun EnsayoNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val onInicio = destination?.hasRoute(InicioRoute::class) == true
    val onRepertorio = destination?.hasRoute(RepertorioRoute::class) == true
    val onSetlists = destination?.hasRoute(SetlistsRoute::class) == true
    val onHerramientas = destination?.hasRoute(HerramientasRoute::class) == true
    val onCuenta = destination?.hasRoute(CuentaRoute::class) == true

    Scaffold(
        modifier = modifier,
        bottomBar = {
            // La barra solo se ve en las pantallas principales, no en ficha, editor ni directo
            if (onInicio || onRepertorio || onSetlists || onHerramientas || onCuenta) {
                NavigationBar {
                    NavigationBarItem(
                        selected = onInicio,
                        onClick = { navController.navigateToTab(InicioRoute) },
                        icon = { Icon(painterResource(R.drawable.ic_home), null) },
                        label = { Text("Inicio") }
                    )
                    NavigationBarItem(
                        selected = onRepertorio,
                        onClick = { navController.navigateToTab(RepertorioRoute) },
                        icon = { Icon(painterResource(R.drawable.ic_music_note), null) },
                        label = { Text("Repertorio") }
                    )
                    NavigationBarItem(
                        selected = onSetlists,
                        onClick = { navController.navigateToTab(SetlistsRoute) },
                        icon = { Icon(painterResource(R.drawable.ic_queue_music), null) },
                        label = { Text("Setlists") }
                    )
                    NavigationBarItem(
                        selected = onHerramientas,
                        onClick = { navController.navigateToTab(HerramientasRoute) },
                        icon = { Icon(painterResource(R.drawable.ic_handyman), null) },
                        label = { Text("Extras", maxLines = 1) }
                    )
                    NavigationBarItem(
                        selected = onCuenta,
                        onClick = { navController.navigateToTab(CuentaRoute) },
                        icon = { Icon(painterResource(R.drawable.ic_person), null) },
                        label = { Text("Cuenta") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = InicioRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<InicioRoute> {
                InicioScreen(
                    onEventClick = { id -> navController.navigate(SetlistDetailRoute(id)) },
                    onSongClick = { id -> navController.navigate(CancionRoute(id)) },
                    onGoToSetlists = { navController.navigateToTab(SetlistsRoute) }
                )
            }
            composable<RepertorioRoute> {
                RepertorioScreen(
                    onSongClick = { id -> navController.navigate(CancionRoute(id)) },
                    onAddClick = { navController.navigate(EditorRoute()) }
                )
            }
            composable<SetlistsRoute> {
                SetlistsScreen(
                    onSetlistClick = { id -> navController.navigate(SetlistDetailRoute(id)) },
                    onSharedClick = { id -> navController.navigate(CompartidoRoute(id)) }
                )
            }
            composable<SetlistDetailRoute> {
                SetlistDetailScreen(
                    onBack = { navController.popBackStack() },
                    onSongClick = { id -> navController.navigate(CancionRoute(id)) },
                    onLiveMode = { setlistId, songId ->
                        navController.navigate(DirectoRoute(songId, setlistId = setlistId))
                    },
                    onMusicians = { setlistId, name ->
                        navController.navigate(MusicosRoute(setlistId, name))
                    }
                )
            }
            composable<MusicosRoute> {
                MusicosScreen(onBack = { navController.popBackStack() })
            }
            composable<CompartidoRoute> {
                CompartidoScreen(
                    onBack = { navController.popBackStack() },
                    onSongClick = { setlistId, songId ->
                        navController.navigate(CancionRoute(songId, sharedSetlistId = setlistId))
                    },
                    onLiveMode = { setlistId, songId ->
                        navController.navigate(
                            DirectoRoute(songId, setlistId = setlistId, shared = true)
                        )
                    }
                )
            }
            composable<CancionRoute> { entry ->
                val route = entry.toRoute<CancionRoute>()
                CancionScreen(
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate(EditorRoute(id)) },
                    onLiveMode = { id, semitones ->
                        val sharedId = route.sharedSetlistId
                        // De una canción compartida, el directo recorre todo ese setlist
                        val target = if (sharedId != null) {
                            DirectoRoute(id, setlistId = sharedId, shared = true)
                        } else {
                            DirectoRoute(id, semitones)
                        }
                        navController.navigate(target)
                    }
                )
            }
            composable<EditorRoute> {
                EditorScreen(onDone = { navController.popBackStack() })
            }
            composable<DirectoRoute> {
                DirectoScreen(onExit = { navController.popBackStack() })
            }
            composable<HerramientasRoute> {
                HerramientasScreen(
                    onOpen = { herramienta ->
                        when (herramienta) {
                            Herramienta.ACORDES_GUITARRA -> navController.navigate(AcordesRoute)
                            Herramienta.ACORDES_PIANO -> navController.navigate(AcordesPianoRoute)
                            Herramienta.AFINADOR -> navController.navigate(AfinadorRoute)
                        }
                    }
                )
            }
            composable<AcordesRoute> {
                AcordesScreen(
                    instrument = ChordInstrument.GUITAR,
                    onBack = { navController.popBackStack() }
                )
            }
            composable<AcordesPianoRoute> {
                AcordesScreen(
                    instrument = ChordInstrument.PIANO,
                    onBack = { navController.popBackStack() }
                )
            }
            composable<AfinadorRoute> {
                AfinadorScreen(onBack = { navController.popBackStack() })
            }
            composable<CuentaRoute> {
                CuentaScreen()
            }
        }
    }
}

private fun NavHostController.navigateToTab(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
