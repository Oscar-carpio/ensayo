package dev.oscarsoria.ensayo.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import dev.oscarsoria.ensayo.ui.notas.NotasScreen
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
// setlistId != null: la abrí desde uno de MIS setlists (el directo recorrerá ese setlist)
@Serializable
data class CancionRoute(
    val id: String,
    val sharedSetlistId: String? = null,
    val setlistId: String? = null
)

// Pantalla para compartir uno de MIS setlists con otros músicos
@Serializable
data class MusicosRoute(val setlistId: String, val name: String)

// Un setlist que me han compartido
@Serializable
data class CompartidoRoute(val id: String)

// El tablón de notas de un setlist (mío o compartido conmigo)
@Serializable
data class NotasRoute(val setlistId: String, val name: String)

@Serializable
data class EditorRoute(val id: String? = null)

@Serializable
data class DirectoRoute(
    val id: String,
    val semitones: Int = 0,
    val setlistId: String? = null,
    // true = setlistId es de un setlist compartido conmigo
    val shared: Boolean = false,
    // true = venimos de "Unirse": conectar al directo de los demás nada más entrar
    val live: Boolean = false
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
fun EnsayoNavHost(
    modifier: Modifier = Modifier,
    badgeViewModel: InvitationBadgeViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val invitationCount by badgeViewModel.count.collectAsStateWithLifecycle()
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
                        icon = {
                            // Con invitaciones sin contestar sale un número encima del icono
                            BadgedBox(
                                badge = {
                                    if (invitationCount > 0) Badge { Text("$invitationCount") }
                                }
                            ) {
                                Icon(painterResource(R.drawable.ic_queue_music), null)
                            }
                        },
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
                    onGoToSetlists = { navController.navigateToTab(SetlistsRoute) },
                    onJoinLive = { session ->
                        // Si aún no sabemos la canción, la primera: el líder nos moverá enseguida
                        navController.navigate(
                            DirectoRoute(
                                id = session.songId.orEmpty(),
                                setlistId = session.setlistId,
                                shared = !session.yours,
                                live = true
                            )
                        )
                    },
                    onQuickSetlistClick = { setlist ->
                        val route = if (setlist.isShared) {
                            CompartidoRoute(setlist.id)
                        } else {
                            SetlistDetailRoute(setlist.id)
                        }
                        navController.navigate(route)
                    }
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
            composable<SetlistDetailRoute> { entry ->
                val setlistId = entry.toRoute<SetlistDetailRoute>().id
                SetlistDetailScreen(
                    onBack = { navController.popBackStack() },
                    onSongClick = { id ->
                        navController.navigate(CancionRoute(id, setlistId = setlistId))
                    },
                    onLiveMode = { setlistId, songId ->
                        navController.navigate(DirectoRoute(songId, setlistId = setlistId))
                    },
                    onMusicians = { setlistId, name ->
                        navController.navigate(MusicosRoute(setlistId, name))
                    },
                    onNotes = { setlistId, name ->
                        navController.navigate(NotasRoute(setlistId, name))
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
                    },
                    onNotes = { setlistId, name ->
                        navController.navigate(NotasRoute(setlistId, name))
                    }
                )
            }
            composable<NotasRoute> {
                NotasScreen(onBack = { navController.popBackStack() })
            }
            composable<CancionRoute> { entry ->
                val route = entry.toRoute<CancionRoute>()
                CancionScreen(
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate(EditorRoute(id)) },
                    onLiveMode = { id, semitones ->
                        val sharedId = route.sharedSetlistId
                        val ownSetlistId = route.setlistId
                        // Si la abrí desde un setlist, el directo recorre todo ese setlist
                        // empezando por esta canción. Si no, solo esta canción.
                        val target = when {
                            sharedId != null ->
                                DirectoRoute(id, setlistId = sharedId, shared = true)
                            ownSetlistId != null -> DirectoRoute(id, setlistId = ownSetlistId)
                            else -> DirectoRoute(id, semitones)
                        }
                        navController.navigate(target)
                    }
                )
            }
            composable<EditorRoute> {
                EditorScreen(onDone = { navController.popBackStack() })
            }
            composable<DirectoRoute> { entry ->
                val route = entry.toRoute<DirectoRoute>()
                DirectoScreen(onExit = { navController.exitLiveMode(route) })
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

/**
 * Al salir del directo de un setlist vamos directos a ese setlist, aunque hayamos
 * entrado desde la ficha de una canción (Setlist → Canción → Directo → Setlist).
 * popBackStack<T>(inclusive = false) quita pantallas hasta dejar arriba la última T.
 */
private fun NavHostController.exitLiveMode(route: DirectoRoute) {
    val setlistId = route.setlistId
    if (setlistId == null) {
        // Canción suelta: volvemos a su ficha, como antes
        popBackStack()
        return
    }
    val found = if (route.shared) {
        popBackStack<CompartidoRoute>(inclusive = false)
    } else {
        popBackStack<SetlistDetailRoute>(inclusive = false)
    }
    // Por si el setlist no estaba en la pila: lo abrimos y quitamos el directo
    if (!found) {
        val target: Any = if (route.shared) {
            CompartidoRoute(setlistId)
        } else {
            SetlistDetailRoute(setlistId)
        }
        navigate(target) { popUpTo<DirectoRoute> { inclusive = true } }
    }
}

private fun NavHostController.navigateToTab(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
