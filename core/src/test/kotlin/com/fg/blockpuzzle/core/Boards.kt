package com.fg.blockpuzzle.core

fun boardOf(vararg filled: Cell): Board = Board(
    List(100) { i -> if (Cell(i / 10, i % 10) in filled) 1 else 0 },
)

/** Everything filled except the main diagonal and (0, 9). */
fun nearlyFull(): Board = Board(
    List(100) { i -> if (i / 10 == i % 10 || i == 9) 0 else 1 },
)

/** Row `row` filled except column 0. */
fun rowsMissingFirst(vararg rows: Int): Board =
    boardOf(*rows.flatMap { r -> (1..9).map { Cell(r, it) } }.toTypedArray())
