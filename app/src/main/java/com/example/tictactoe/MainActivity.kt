package com.example.tictactoe

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

/**
 * MainActivity - versión compatible con minSdk 21.
 * - Usa ContextCompat.getColor(...) (no getColor) para evitar el error API 23.
 * - Maneja nombres (desde EditText), puntuaciones, tablero 3x3 y reset.
 * - Resalta la línea ganadora en verde del sistema.
 */
class MainActivity : AppCompatActivity() {

    // UI
    private lateinit var etPlayerX: EditText
    private lateinit var etPlayerO: EditText
    private lateinit var btnSetNames: Button
    private lateinit var btnReset: Button

    private lateinit var gridLayout: GridLayout
    private lateinit var buttons: Array<Button>

    private lateinit var tvStatus: TextView
    private lateinit var tvPlayerXName: TextView
    private lateinit var tvPlayerOName: TextView
    private lateinit var tvScoreX: TextView
    private lateinit var tvScoreO: TextView

    // Juego
    private var board = Array(9) { "" }         // "", "X" o "O"
    private var currentPlayer = "X"
    private var gameOver = false

    // Puntuaciones
    private var scoreX = 0
    private var scoreO = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // referencias UI
        etPlayerX = findViewById(R.id.etPlayerX)
        etPlayerO = findViewById(R.id.etPlayerO)
        btnSetNames = findViewById(R.id.btnSetNames)
        btnReset = findViewById(R.id.btnReset)

        gridLayout = findViewById(R.id.gridLayout)
        buttons = Array(9) { i -> gridLayout.getChildAt(i) as Button }

        tvStatus = findViewById(R.id.tvStatus)
        tvPlayerXName = findViewById(R.id.tvPlayerXName)
        tvPlayerOName = findViewById(R.id.tvPlayerOName)
        tvScoreX = findViewById(R.id.tvScoreX)
        tvScoreO = findViewById(R.id.tvScoreO)

        // listeners
        buttons.forEachIndexed { index, button ->
            button.setOnClickListener { onCellClicked(index) }
        }

        btnReset.setOnClickListener { resetGameFull() }

        btnSetNames.setOnClickListener {
            applyPlayerNames()
        }

        // inicializar UI
        tvPlayerXName.text = getString(R.string.player_x)    // si tienes @string/player_x
        tvPlayerOName.text = getString(R.string.player_o)    // si tienes @string/player_o
        updateScoreViews()
        updateStatusView()
    }

    // Cuando se pulsa una celda del tablero
    private fun onCellClicked(index: Int) {
        if (gameOver) return
        if (board[index].isNotEmpty()) return

        // marcar tablero y botón
        board[index] = currentPlayer
        val btn = buttons[index]
        btn.text = currentPlayer

        // color de X y O usando ContextCompat para compatibilidad
        val color = if (currentPlayer == "X")
            ContextCompat.getColor(this, R.color.x_color)
        else
            ContextCompat.getColor(this, R.color.o_color)
        btn.setTextColor(color)

        // comprobar ganador (devuelve línea ganadora o null)
        val winLine = findWinningLine()
        if (winLine != null) {
            // resaltar línea ganadora (usar color del sistema para asegurar que exista)
            val green = ContextCompat.getColor(this, android.R.color.holo_green_dark)
            for (i in winLine) buttons[i].setTextColor(green)

            // actualizar estado y puntuaciones
            gameOver = true
            if (currentPlayer == "X") scoreX++ else scoreO++
            updateScoreViews()

// Usando el placeholder del string
            tvStatus.text = getString(R.string.winner, currentPlayer)
            return
        }

        // empate
        if (board.all { it.isNotEmpty() }) {
            gameOver = true
            tvStatus.text = getString(R.string.draw)  // si tienes @string/draw
            return
        }

        // cambiar jugador
        currentPlayer = if (currentPlayer == "X") "O" else "X"
        updateStatusView()
    }

    // Aplicar nombres desde los EditText a las TextViews de la UI
    private fun applyPlayerNames() {
        val nameX = etPlayerX.text.toString().trim().ifEmpty { getString(R.string.player_x) }
        val nameO = etPlayerO.text.toString().trim().ifEmpty { getString(R.string.player_o) }
        tvPlayerXName.text = nameX
        tvPlayerOName.text = nameO
        updateScoreViews()
    }

    // Devuelve el array de 3 índices si hay línea ganadora, o null si no
    private fun findWinningLine(): IntArray? {
        val lines = arrayOf(
            intArrayOf(0, 1, 2),
            intArrayOf(3, 4, 5),
            intArrayOf(6, 7, 8),
            intArrayOf(0, 3, 6),
            intArrayOf(1, 4, 7),
            intArrayOf(2, 5, 8),
            intArrayOf(0, 4, 8),
            intArrayOf(2, 4, 6)
        )

        for (line in lines) {
            val a = line[0]
            val b = line[1]
            val c = line[2]
            if (board[a].isNotEmpty()
                && board[a] == board[b]
                && board[a] == board[c]
            ) {
                return line
            }
        }
        return null
    }

    // Actualizar texto de status
    private fun updateStatusView() {
        tvStatus.text = getString(R.string.turn_of, currentPlayer)
        }

    // Actualizar vistas de puntaje
    private fun updateScoreViews() {
        tvScoreX.text = scoreX.toString()
        tvScoreO.text = scoreO.toString()
    }

    // Reinicia sólo el tablero (mantiene puntajes)
    private fun resetBoard() {
        for (i in board.indices) {
            board[i] = ""
            buttons[i].text = ""
            // restaurar color por defecto (negro)
            buttons[i].setTextColor(ContextCompat.getColor(this, android.R.color.black))
        }
        gameOver = false
        currentPlayer = "X"
        updateStatusView()
    }

    // Reinicia juego completo (puntajes incluidos)
    private fun resetGameFull() {
        resetBoard()
        scoreX = 0
        scoreO = 0
        updateScoreViews()
    }
}
