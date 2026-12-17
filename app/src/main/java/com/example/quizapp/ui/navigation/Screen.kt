package com.example.quizapp.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object SingleplayerSetup : Screen("singleplayer_setup")
    object SingleplayerGame : Screen("singleplayer_game")
    object SingleplayerResult : Screen("singleplayer_result")
    object Multiplayer : Screen("multiplayer")
    object MultiplayerGame : Screen("multiplayer_game")
    object MultiplayerResult : Screen("multiplayer_result")
    object QuestionManagement : Screen("question_management")
    object QuestionDetail : Screen("question_detail/{questionId}") {
        fun route(questionId: Int) = "question_detail/$questionId"
    }
    object Scoreboard : Screen("scoreboard")
    object ScoreDetail : Screen("score_detail/{scoreId}/{playerName}/{score}") {
        fun route(scoreId: Int, playerName: String, score: Int) =
            "score_detail/$scoreId/${playerName.replace("/", "-")}/$score"
    }
}
