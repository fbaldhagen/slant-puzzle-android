package dev.fbaldhagen.slant.data.mapper

import dev.fbaldhagen.slant.data.local.entity.SavedGameEntity
import dev.fbaldhagen.slant.domain.model.Board
import dev.fbaldhagen.slant.domain.model.Cell
import dev.fbaldhagen.slant.domain.model.CellAction
import dev.fbaldhagen.slant.domain.model.CluePoint
import dev.fbaldhagen.slant.domain.model.Difficulty
import dev.fbaldhagen.slant.domain.model.GameState
import dev.fbaldhagen.slant.domain.model.SlantDirection
import org.json.JSONArray
import org.json.JSONObject

object BoardMapper {

    fun gameStateToEntity(state: GameState): SavedGameEntity {
        return SavedGameEntity(
            boardSize = state.board.size,
            difficulty = state.difficulty.name,
            cellsJson = cellsToJson(state.board.cells),
            cluesJson = cluesToJson(state.board.clues),
            elapsedSeconds = state.elapsedSeconds,
            moveCount = state.moveCount,
            hintsUsed = state.hintsUsed,
            undoStackJson = actionsToJson(state.undoStack),
            redoStackJson = actionsToJson(state.redoStack)
        )
    }

    fun entityToGameState(entity: SavedGameEntity): GameState {
        val size = entity.boardSize
        val cells = jsonToCells(entity.cellsJson, size)
        val clues = jsonToClues(entity.cluesJson, size)
        val board = Board(size, cells, clues)

        return GameState(
            board = board,
            difficulty = Difficulty.valueOf(entity.difficulty),
            elapsedSeconds = entity.elapsedSeconds,
            moveCount = entity.moveCount,
            hintsUsed = entity.hintsUsed,
            undoStack = jsonToActions(entity.undoStackJson),
            redoStack = jsonToActions(entity.redoStackJson)
        )
    }

    private fun cellsToJson(cells: List<List<Cell>>): String {
        val arr = JSONArray()
        cells.forEach { row ->
            val rowArr = JSONArray()
            row.forEach { cell ->
                rowArr.put(cell.direction?.name ?: "EMPTY")
            }
            arr.put(rowArr)
        }
        return arr.toString()
    }

    private fun jsonToCells(json: String, size: Int): List<List<Cell>> {
        val arr = JSONArray(json)
        return List(size) { r ->
            val rowArr = arr.getJSONArray(r)
            List(size) { c ->
                val dirStr = rowArr.getString(c)
                val direction = if (dirStr == "EMPTY") null else SlantDirection.valueOf(dirStr)
                Cell(r, c, direction)
            }
        }
    }

    private fun cluesToJson(clues: List<List<CluePoint>>): String {
        val arr = JSONArray()
        clues.forEach { row ->
            val rowArr = JSONArray()
            row.forEach { clue ->
                rowArr.put(clue.value)
            }
            arr.put(rowArr)
        }
        return arr.toString()
    }

    private fun jsonToClues(json: String, size: Int): List<List<CluePoint>> {
        val arr = JSONArray(json)
        return List(size + 1) { r ->
            val rowArr = arr.getJSONArray(r)
            List(size + 1) { c ->
                CluePoint(r, c, rowArr.getInt(c))
            }
        }
    }

    private fun actionsToJson(actions: List<CellAction>): String {
        val arr = JSONArray()
        actions.forEach { action ->
            val obj = JSONObject().apply {
                put("row", action.row)
                put("col", action.col)
                put("prev", action.previousDirection?.name ?: "EMPTY")
                put("new", action.newDirection?.name ?: "EMPTY")
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun jsonToActions(json: String): List<CellAction> {
        val arr = JSONArray(json)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            CellAction(
                row = obj.getInt("row"),
                col = obj.getInt("col"),
                previousDirection = obj.getString("prev").let {
                    if (it == "EMPTY") null else SlantDirection.valueOf(it)
                },
                newDirection = obj.getString("new").let {
                    if (it == "EMPTY") null else SlantDirection.valueOf(it)
                }
            )
        }
    }
}