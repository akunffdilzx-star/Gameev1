package com.example

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.audio.LocalMicController
import com.example.audio.LocalMicState
import com.example.audio.LocalOnRequestMicToggle
import com.example.audio.SoundEffect
import com.example.data.GameId
import com.example.games.chess.ChessGameScreen
import com.example.games.drawguess.DrawGuessGameScreen
import com.example.games.poker.PokerGameScreen
import com.example.games.uno.UnoGameScreen
import com.example.games.unoflip.UnoFlipGameScreen
import com.example.games.unonomercy.UnoNoMercyGameScreen
import com.example.games.wordguess.WordGuessGameScreen
import com.example.online.OnlineAuthUiState
import com.example.online.OnlineMabarScreen
import com.example.online.OnlineMabarViewModel
import com.example.rank.SeasonResetPopupDialog
import com.example.social.SocialAndRankViewModel
import com.example.ui.screens.AuthGateScreen
import com.example.ui.screens.FluxPartyViewModel
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.NicknameOnboardingScreen
import com.example.ui.screens.RankScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SkinGalleryScreen
import com.example.skins.BorderSkinCatalog
import com.example.skins.CardSkinCatalog
import com.example.skins.LocalActiveBorderSkin
import com.example.skins.LocalActiveCardSkin
import com.example.skins.LocalActiveNicknameSkin
import com.example.skins.LocalActiveSkin
import com.example.skins.LocalActiveWinEffect
import com.example.skins.NicknameSkinCatalog
import com.example.skins.SkinCatalog
import com.example.skins.WinEffectCatalog
import com.example.ui.theme.FluxCoral
import com.example.ui.theme.FluxCyan
import com.example.ui.theme.FluxPartyTheme
import com.example.ui.theme.FluxPink
import com.example.ui.theme.LiquidGlassBackdrop
import com.example.ui.theme.LiquidGlassButton
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassSecondaryButton
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: FluxPartyViewModel = viewModel()
            val onlineVm: OnlineMabarViewModel = viewModel()
            val socialVm: SocialAndRankViewModel = viewModel()
            val context = LocalContext.current

            val settings by vm.settings.collectAsStateWithLifecycle()
            val lobbyConfig by vm.lobbyConfig.collectAsStateWithLifecycle()
            val micState by vm.micState.collectAsStateWithLifecycle()
            val authState by onlineVm.authState.collectAsStateWithLifecycle()
            val onlineError by onlineVm.errorMessage.collectAsStateWithLifecycle()
            val activeRoom by onlineVm.activeRoom.collectAsStateWithLifecycle()

            val accountProfile by socialVm.accountProfile.collectAsStateWithLifecycle()
            val isInitializingAccount by socialVm.isInitializingAccount.collectAsStateWithLifecycle()
            val myRank by socialVm.myRank.collectAsStateWithLifecycle()
            val rankHistory by socialVm.rankHistory.collectAsStateWithLifecycle()
            val leaderboard by socialVm.leaderboard.collectAsStateWithLifecycle()
            val friendships by socialVm.friendships.collectAsStateWithLifecycle()
            val friendPresence by socialVm.friendPresence.collectAsStateWithLifecycle()
            val incomingInvites by socialVm.incomingInvites.collectAsStateWithLifecycle()
            val resetPopup by socialVm.resetPopup.collectAsStateWithLifecycle()
            val currentSeason by socialVm.currentSeason.collectAsStateWithLifecycle()
            val searchResult by socialVm.searchResult.collectAsStateWithLifecycle()
            val statusBanner by socialVm.statusBanner.collectAsStateWithLifecycle()
            val socialBusy by socialVm.isBusy.collectAsStateWithLifecycle()
            val lastMatchDelta by socialVm.lastMatchDeltaMessage.collectAsStateWithLifecycle()

            val micPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                vm.mic.onPermissionResult(granted)
            }

            val toggleMicAction: () -> Unit = {
                vm.audio.play(SoundEffect.UI_CLICK)
                if (micState.isMicOn) {
                    vm.mic.disableMic()
                } else {
                    vm.mic.refreshPermission()
                    if (vm.mic.state.value.hasPermission) {
                        vm.mic.enableMic()
                    } else {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> {
                            vm.audio.onForeground()
                            vm.mic.refreshPermission()
                            socialVm.refreshSeasonClock()
                            socialVm.startPresenceHeartbeat()
                        }
                        Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                            vm.audio.onBackground()
                            vm.mic.onBackground()
                            socialVm.stopPresenceHeartbeat()
                        }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            // Bind social & rank listeners strictly to the authenticated Google UID
            val currentUser = (authState as? OnlineAuthUiState.SignedIn)?.user
            LaunchedEffect(currentUser?.uid) {
                if (currentUser != null) {
                    socialVm.bindSignedInUser(
                        uid = currentUser.uid,
                        fallbackName = currentUser.displayName ?: settings.playerName,
                        avatarIndex = settings.avatarIndex
                    )
                } else {
                    socialVm.clearSession()
                }
            }

            // Sync account nickname only when Google account initializes, without overwriting switched local profiles
            LaunchedEffect(accountProfile?.uid, accountProfile?.nicknameSet) {
                val prof = accountProfile
                if (prof != null && prof.nicknameSet && prof.nickname.isNotBlank() && settings.profiles.size <= 1) {
                    if (prof.nickname != settings.playerName) {
                        vm.updateProfile(prof.nickname, prof.avatarIndex)
                    }
                }
            }

            val activeSkin = remember(accountProfile?.equippedSkin) {
                SkinCatalog.getById(accountProfile?.equippedSkin)
            }
            val activeCardSkin = remember(accountProfile?.equippedCardSkin) {
                CardSkinCatalog.getById(accountProfile?.equippedCardSkin)
            }
            val activeBorderSkin = remember(accountProfile?.equippedBorder) {
                BorderSkinCatalog.getById(accountProfile?.equippedBorder)
            }
            val activeNicknameSkin = remember(accountProfile?.equippedNicknameSkin) {
                NicknameSkinCatalog.getById(accountProfile?.equippedNicknameSkin)
            }
            val activeWinEffect = remember(accountProfile?.equippedWinEffect) {
                WinEffectCatalog.getById(accountProfile?.equippedWinEffect)
            }

            CompositionLocalProvider(
                LocalMicState provides micState,
                LocalOnRequestMicToggle provides toggleMicAction,
                LocalMicController provides vm.mic,
                LocalActiveSkin provides activeSkin,
                LocalActiveCardSkin provides activeCardSkin,
                LocalActiveBorderSkin provides activeBorderSkin,
                LocalActiveNicknameSkin provides activeNicknameSkin,
                LocalActiveWinEffect provides activeWinEffect
            ) {
                FluxPartyTheme(lightweightGlass = settings.lightweightGlass) {
                    when {
                        currentUser == null -> {
                            AuthGateScreen(
                                isSigningIn = authState is OnlineAuthUiState.SigningIn,
                                errorMessage = onlineError,
                                onSignInWithGoogle = {
                                    onlineVm.signInWithGoogle(context, settings.playerName, settings.avatarIndex)
                                }
                            )
                        }

                        isInitializingAccount && accountProfile == null -> {
                            LiquidGlassBackdrop {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = FluxCyan)
                                }
                            }
                        }

                        !isInitializingAccount && accountProfile == null && !statusBanner.isNullOrBlank() -> {
                            LiquidGlassBackdrop {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    LiquidGlassCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .widthIn(max = 420.dp),
                                        accentColor = FluxCoral
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(20.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Text(
                                                text = "Gagal Memuat Akun",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = statusBanner ?: "Terjadi kendala saat menyiapkan profil.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextSecondary,
                                                textAlign = TextAlign.Center
                                            )
                                            LiquidGlassButton(
                                                text = "Coba Lagi",
                                                onClick = {
                                                    socialVm.retryInitUser(
                                                        fallbackName = currentUser.displayName ?: settings.playerName,
                                                        avatarIndex = settings.avatarIndex
                                                    )
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                                testTag = "retry_account_init_button"
                                            )
                                            LiquidGlassSecondaryButton(
                                                text = "Ganti Akun Google",
                                                onClick = {
                                                    onlineVm.signOut(context) {
                                                        socialVm.setOfflineBeforeSignOut()
                                                        socialVm.clearSession()
                                                    }
                                                },
                                                accentColor = FluxPink,
                                                modifier = Modifier.fillMaxWidth(),
                                                testTag = "error_switch_google_button"
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        accountProfile != null && !accountProfile!!.nicknameSet -> {
                            NicknameOnboardingScreen(
                                account = accountProfile!!,
                                currentPhotoPath = settings.photoPath,
                                isBusy = socialBusy,
                                errorMessage = statusBanner,
                                onPickPhoto = { uri -> vm.setProfilePhoto(uri) },
                                onSaveNickname = { nick, avatar ->
                                    vm.updateProfile(nick, avatar)
                                    socialVm.saveNickname(nick, avatar)
                                },
                                onSignOut = {
                                    onlineVm.signOut(context) {
                                        socialVm.setOfflineBeforeSignOut()
                                        socialVm.clearSession()
                                    }
                                }
                            )
                        }

                        else -> {
                            key(currentUser.uid) {
                                val snackbarHostState = remember { SnackbarHostState() }
                                LaunchedEffect(lastMatchDelta) {
                                    val msg = lastMatchDelta ?: return@LaunchedEffect
                                    snackbarHostState.showSnackbar(msg)
                                    socialVm.clearLastMatchDelta()
                                }

                                val navController = rememberNavController()
                                val pendingFriendReqCount = remember(friendships, currentUser.uid) {
                                    friendships.count { !it.isAccepted && it.targetUid == currentUser.uid }
                                }

                                Scaffold(
                                    containerColor = Color.Transparent,
                                    snackbarHost = { SnackbarHost(snackbarHostState) }
                                ) { _ ->
                                    NavHost(
                                        navController = navController,
                                        startDestination = "home",
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        composable("home") {
                                            HomeScreen(
                                                settings = settings,
                                                accountProfile = accountProfile,
                                                myRank = myRank,
                                                season = currentSeason,
                                                incomingInvites = incomingInvites,
                                                friendRequestCount = pendingFriendReqCount,
                                                onSelectGame = { gameId ->
                                                    vm.prepareLobby(gameId)
                                                    navController.navigate("lobby/${gameId.routeKey}")
                                                },
                                                onOpenRules = { gameId ->
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    navController.navigate("rules/${gameId.routeKey}")
                                                },
                                                onOpenOnlineMabar = {
                                                    vm.audio.play(SoundEffect.MENU_TRANSITION)
                                                    navController.navigate("online/${GameId.CHESS.routeKey}")
                                                },
                                                onOpenRank = {
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    navController.navigate("rank")
                                                },
                                                onOpenFriends = {
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    navController.navigate("friends")
                                                },
                                                onOpenSkins = {
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    navController.navigate("skins")
                                                },
                                                onAcceptInvite = { invite ->
                                                    socialVm.respondToInvite(invite.id, accept = true)
                                                    onlineVm.joinRoom(
                                                        code = invite.roomCode,
                                                        playerName = accountProfile?.nickname ?: settings.playerName,
                                                        avatarIndex = accountProfile?.avatarIndex ?: settings.avatarIndex,
                                                        micEnabled = micState.isMicOn
                                                    )
                                                    navController.navigate("online/${invite.gameId}")
                                                },
                                                onDeclineInvite = { invite ->
                                                    socialVm.respondToInvite(invite.id, accept = false)
                                                },
                                                onSelectProfile = { profileId ->
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    vm.selectProfile(profileId)
                                                },
                                                onAddProfile = { name, avatar, photoUri ->
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    vm.addProfile(name, avatar, photoUri)
                                                },
                                                onPickActivePhoto = { uri ->
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    vm.setProfilePhoto(uri)
                                                },
                                                onClearActivePhoto = {
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    vm.clearProfilePhoto()
                                                },
                                                onOpenSettings = {
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    navController.navigate("settings")
                                                },
                                                onToggleMute = { vm.toggleMute() },
                                                onSwitchGoogleAccount = {
                                                    onlineVm.signOut(context) {
                                                        socialVm.setOfflineBeforeSignOut()
                                                        socialVm.clearSession()
                                                    }
                                                }
                                            )
                                        }

                                        composable("rank") {
                                            RankScreen(
                                                account = accountProfile,
                                                myRank = myRank,
                                                history = rankHistory,
                                                leaderboard = leaderboard,
                                                season = currentSeason,
                                                isMuted = settings.isMuted,
                                                onToggleMute = { vm.toggleMute() },
                                                onEquipCosmetics = { border, title, skin ->
                                                    socialVm.equipCosmetics(border, title, skin)
                                                },
                                                onOpenSkins = {
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    navController.navigate("skins")
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable("skins") {
                                            SkinGalleryScreen(
                                                account = accountProfile,
                                                myRank = myRank,
                                                avatarIndex = settings.avatarIndex,
                                                photoPath = settings.photoPath,
                                                statusBanner = statusBanner,
                                                isBusy = socialBusy,
                                                isMuted = settings.isMuted,
                                                onToggleMute = { vm.toggleMute() },
                                                onEquipCosmetic = { kind, itemId, itemName ->
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    socialVm.equipCosmeticItem(kind, itemId, itemName)
                                                },
                                                onPurchaseCosmetic = { kind, itemId, itemName, cost ->
                                                    vm.audio.play(SoundEffect.VICTORY)
                                                    socialVm.purchaseCosmeticItem(kind, itemId, itemName, cost)
                                                },
                                                onClearBanner = { socialVm.clearStatusBanner() },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable("friends") {
                                            FriendsScreen(
                                                account = accountProfile,
                                                friendships = friendships,
                                                friendPresence = friendPresence,
                                                incomingInvites = incomingInvites,
                                                searchResult = searchResult,
                                                statusBanner = statusBanner,
                                                isBusy = socialBusy,
                                                isMuted = settings.isMuted,
                                                activeRoomCode = activeRoom?.roomCode,
                                                onToggleMute = { vm.toggleMute() },
                                                onSearchById = { socialVm.searchFriendById(it) },
                                                onClearSearch = { socialVm.clearSearchResult() },
                                                onSendFriendRequest = { socialVm.sendFriendRequest(it) },
                                                onAcceptFriendRequest = { socialVm.acceptFriendRequest(it) },
                                                onRemoveFriendship = { socialVm.removeFriendship(it) },
                                                onInviteFriendToNewOrActiveRoom = { fUid, fName, gameId ->
                                                    val currentCode = activeRoom?.roomCode
                                                    if (currentCode != null) {
                                                        socialVm.inviteFriendToRoom(fUid, fName, currentCode, gameId)
                                                        navController.navigate("online/${gameId.routeKey}")
                                                    } else {
                                                        onlineVm.createRoomForInvite(
                                                            gameId = gameId,
                                                            playerName = accountProfile?.nickname ?: settings.playerName,
                                                            avatarIndex = accountProfile?.avatarIndex ?: settings.avatarIndex,
                                                            micEnabled = micState.isMicOn
                                                        ) { newCode ->
                                                            socialVm.inviteFriendToRoom(fUid, fName, newCode, gameId)
                                                            navController.navigate("online/${gameId.routeKey}")
                                                        }
                                                    }
                                                },
                                                onAcceptInvite = { invite ->
                                                    socialVm.respondToInvite(invite.id, accept = true)
                                                    onlineVm.joinRoom(
                                                        code = invite.roomCode,
                                                        playerName = accountProfile?.nickname ?: settings.playerName,
                                                        avatarIndex = accountProfile?.avatarIndex ?: settings.avatarIndex,
                                                        micEnabled = micState.isMicOn
                                                    )
                                                    navController.navigate("online/${invite.gameId}")
                                                },
                                                onDeclineInvite = { invite ->
                                                    socialVm.respondToInvite(invite.id, accept = false)
                                                },
                                                onClearBanner = { socialVm.clearStatusBanner() },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(
                                            route = "lobby/{gameKey}",
                                            arguments = listOf(navArgument("gameKey") { type = NavType.StringType })
                                        ) { backStackEntry ->
                                            val key = backStackEntry.arguments?.getString("gameKey")
                                            val gameId = GameId.entries.firstOrNull { it.routeKey == key } ?: GameId.CHESS
                                            LobbyScreen(
                                                config = lobbyConfig.copy(gameId = gameId),
                                                savedProfiles = settings.profiles,
                                                isMuted = settings.isMuted,
                                                onUpdateConfig = { transform -> vm.updateLobby(transform) },
                                                onOpenOnlineMabar = {
                                                    vm.audio.play(SoundEffect.MENU_TRANSITION)
                                                    navController.navigate("online/${gameId.routeKey}")
                                                },
                                                onBack = { navController.popBackStack() },
                                                onToggleMute = { vm.toggleMute() },
                                                onOpenRules = {
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    navController.navigate("rules/${gameId.routeKey}")
                                                },
                                                onStartGame = {
                                                    vm.audio.play(SoundEffect.GAME_START)
                                                    navController.navigate("play/${gameId.routeKey}")
                                                }
                                            )
                                        }

                                        composable(
                                            route = "online/{gameKey}",
                                            arguments = listOf(navArgument("gameKey") { type = NavType.StringType })
                                        ) { backStackEntry ->
                                            val key = backStackEntry.arguments?.getString("gameKey")
                                            val initialGame = GameId.entries.firstOrNull { it.routeKey == key } ?: GameId.CHESS
                                            OnlineMabarScreen(
                                                onlineVm = onlineVm,
                                                settings = settings,
                                                initialGameId = initialGame,
                                                audioEngine = vm.audio,
                                                onToggleMute = { vm.toggleMute() },
                                                onOpenRules = { gid ->
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    navController.navigate("rules/${gid.routeKey}")
                                                },
                                                onOpenFriends = {
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    navController.navigate("friends")
                                                },
                                                onMatchFinished = { roomCode, version, didWin, isRankedEligible ->
                                                    socialVm.recordMatchOutcomeOnce(roomCode, version, didWin, isRankedEligible)
                                                },
                                                onBack = {
                                                    onlineVm.detachRoomViewOnly()
                                                    navController.popBackStack()
                                                }
                                            )
                                        }

                                        composable(
                                            route = "rules/{gameKey}",
                                            arguments = listOf(navArgument("gameKey") { type = NavType.StringType })
                                        ) { backStackEntry ->
                                            val key = backStackEntry.arguments?.getString("gameKey")
                                            val gameId = GameId.entries.firstOrNull { it.routeKey == key } ?: GameId.CHESS
                                            RulesScreen(
                                                gameId = gameId,
                                                isMuted = settings.isMuted,
                                                onBack = { navController.popBackStack() },
                                                onToggleMute = { vm.toggleMute() }
                                            )
                                        }

                                        composable("settings") {
                                            SettingsScreen(
                                                settings = settings,
                                                onUpdateProfile = { name, avatar ->
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    vm.updateProfile(name, avatar)
                                                    socialVm.saveNickname(name, avatar)
                                                },
                                                onPickProfilePhoto = { uri ->
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    vm.setProfilePhoto(uri)
                                                },
                                                onClearProfilePhoto = {
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    vm.clearProfilePhoto()
                                                },
                                                onAddProfile = { name, avatar, photoUri ->
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    vm.addProfile(name, avatar, photoUri)
                                                },
                                                onSelectProfile = { profileId ->
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    vm.selectProfile(profileId)
                                                },
                                                onDeleteProfile = { profileId ->
                                                    vm.audio.play(SoundEffect.UI_CLICK)
                                                    vm.deleteProfile(profileId)
                                                },
                                                onToggleMute = { vm.toggleMute() },
                                                onMusicVolumeChange = { vm.setMusicVolume(it) },
                                                onSfxVolumeChange = { vm.setSfxVolume(it) },
                                                onLightweightGlassChange = { vm.setLightweightGlass(it) },
                                                onBack = { navController.popBackStack() },
                                                accountUniqueId = accountProfile?.uniqueId,
                                                onSwitchGoogleAccount = {
                                                    onlineVm.signOut(context) {
                                                        socialVm.setOfflineBeforeSignOut()
                                                        socialVm.clearSession()
                                                    }
                                                }
                                            )
                                        }

                                        composable(
                                            route = "play/{gameKey}",
                                            arguments = listOf(navArgument("gameKey") { type = NavType.StringType })
                                        ) { backStackEntry ->
                                            val key = backStackEntry.arguments?.getString("gameKey")
                                            val gameId = GameId.entries.firstOrNull { it.routeKey == key } ?: GameId.CHESS
                                            val mainPlayer = lobbyConfig.playerNames.firstOrNull()?.ifBlank { settings.playerName } ?: settings.playerName

                                            val botConfigs = buildList {
                                                add(mainPlayer to false)
                                                val count = when (gameId) {
                                                    GameId.CHESS -> 1
                                                    GameId.POKER -> lobbyConfig.botCount.coerceIn(2, 3)
                                                    else -> lobbyConfig.botCount.coerceIn(1, 7)
                                                }
                                                for (i in 1..count) {
                                                    add("Bot $i" to true)
                                                }
                                            }
                                            val humanConfigs = lobbyConfig.playerNames.map { it to false }
                                            val activeConfigs = if (lobbyConfig.vsBot) botConfigs else humanConfigs

                                            when (gameId) {
                                                GameId.CHESS -> ChessGameScreen(
                                                    whiteName = mainPlayer,
                                                    blackName = if (lobbyConfig.vsBot) "Bot Taktis" else (lobbyConfig.playerNames.getOrNull(1) ?: "Pemain 2"),
                                                    vsBot = lobbyConfig.vsBot,
                                                    isMuted = settings.isMuted,
                                                    audioEngine = vm.audio,
                                                    onToggleMute = { vm.toggleMute() },
                                                    onOpenHelp = { navController.navigate("rules/${gameId.routeKey}") },
                                                    onExitGame = { navController.popBackStack() }
                                                )

                                                GameId.WORD_GUESS -> WordGuessGameScreen(
                                                    playerNames = lobbyConfig.playerNames,
                                                    difficulty = lobbyConfig.wordDifficulty,
                                                    category = lobbyConfig.wordCategory,
                                                    isMuted = settings.isMuted,
                                                    audioEngine = vm.audio,
                                                    onToggleMute = { vm.toggleMute() },
                                                    onOpenHelp = { navController.navigate("rules/${gameId.routeKey}") },
                                                    onExitGame = { navController.popBackStack() }
                                                )

                                                GameId.UNO -> UnoGameScreen(
                                                    playerConfigs = activeConfigs,
                                                    rules = lobbyConfig.unoRules,
                                                    isMuted = settings.isMuted,
                                                    audioEngine = vm.audio,
                                                    onToggleMute = { vm.toggleMute() },
                                                    onOpenHelp = { navController.navigate("rules/${gameId.routeKey}") },
                                                    onExitGame = { navController.popBackStack() },
                                                    equippedSkin = accountProfile?.equippedSkin.orEmpty()
                                                )

                                                GameId.UNO_FLIP -> UnoFlipGameScreen(
                                                    playerConfigs = activeConfigs,
                                                    isMuted = settings.isMuted,
                                                    audioEngine = vm.audio,
                                                    onToggleMute = { vm.toggleMute() },
                                                    onOpenHelp = { navController.navigate("rules/${gameId.routeKey}") },
                                                    onExitGame = { navController.popBackStack() },
                                                    equippedSkin = accountProfile?.equippedSkin.orEmpty()
                                                )

                                                GameId.UNO_NO_MERCY -> UnoNoMercyGameScreen(
                                                    playerConfigs = activeConfigs,
                                                    config = lobbyConfig.noMercyConfig,
                                                    isMuted = settings.isMuted,
                                                    audioEngine = vm.audio,
                                                    onToggleMute = { vm.toggleMute() },
                                                    onOpenHelp = { navController.navigate("rules/${gameId.routeKey}") },
                                                    onExitGame = { navController.popBackStack() },
                                                    equippedSkin = accountProfile?.equippedSkin.orEmpty()
                                                )

                                                GameId.DRAW_GUESS -> DrawGuessGameScreen(
                                                    playerNames = lobbyConfig.playerNames,
                                                    mode = lobbyConfig.drawMode,
                                                    isMuted = settings.isMuted,
                                                    audioEngine = vm.audio,
                                                    onToggleMute = { vm.toggleMute() },
                                                    onOpenHelp = { navController.navigate("rules/${gameId.routeKey}") },
                                                    onExitGame = { navController.popBackStack() }
                                                )

                                                GameId.POKER -> PokerGameScreen(
                                                    playerConfigs = activeConfigs,
                                                    isMuted = settings.isMuted,
                                                    audioEngine = vm.audio,
                                                    onToggleMute = { vm.toggleMute() },
                                                    onOpenHelp = { navController.navigate("rules/${gameId.routeKey}") },
                                                    onExitGame = { navController.popBackStack() }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Season Reset Popup Dialog ("Season Baru! Rank kamu sekarang Jawara 3")
                                val popup = resetPopup
                                if (popup != null) {
                                    SeasonResetPopupDialog(
                                        outcome = popup,
                                        onDismiss = { socialVm.dismissResetPopup() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
