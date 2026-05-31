package com.madmaxlgndklr.battleservice

import com.madmaxlgndklr.pokedex.ui.battle.BattleEngine
import com.madmaxlgndklr.pokedex.ui.battle.BattlePokemon
import com.madmaxlgndklr.pokedex.ui.battle.BattleState
import com.madmaxlgndklr.pokedex.ui.battle.TurnAction
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class StartRequest(
    val playerTeam: List<BattlePokemon>,
    val opponentTeam: List<BattlePokemon>,
    val gen: Int = 5,
    val initialLog: List<String> = emptyList(),
)

@Serializable
data class TurnRequest(
    val state: BattleState,
    val playerAction: TurnAction,
    val gen: Int = 5,
)

@Serializable
data class SwitchRequest(
    val state: BattleState,
    val newIndex: Int,
)

fun Application.configureBattleRoutes() {
    routing {
        post("/battle/start") {
            val req = call.receive<StartRequest>()
            val state = BattleEngine.startBattle(req.playerTeam, req.opponentTeam, req.initialLog)
            call.respond(HttpStatusCode.OK, state)
        }

        post("/battle/turn") {
            val req = call.receive<TurnRequest>()
            val ongoing = req.state as? BattleState.Ongoing
                ?: return@post call.respond(HttpStatusCode.BadRequest, "State must be 'ongoing'")
            val aiAction = BattleEngine.aiPickAction(
                ongoing.opponentTeam[ongoing.opponentActiveIndex],
                ongoing.playerTeam[ongoing.playerActiveIndex],
                ongoing.opponentTeam,
                req.gen,
            )
            val next = BattleEngine.resolveTurn(req.playerAction, aiAction, ongoing, req.gen)
            call.respond(HttpStatusCode.OK, next)
        }

        post("/battle/switch") {
            val req = call.receive<SwitchRequest>()
            val pending = req.state as? BattleState.PendingSwitch
                ?: return@post call.respond(HttpStatusCode.BadRequest, "State must be 'pending_switch'")
            val next = BattleEngine.confirmSwitch(req.newIndex, pending)
            call.respond(HttpStatusCode.OK, next)
        }
    }
}
