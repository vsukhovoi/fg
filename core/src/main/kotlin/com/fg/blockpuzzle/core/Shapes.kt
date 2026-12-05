package com.fg.blockpuzzle.core

data class Cell(val row: Int, val col: Int)

enum class ShapeKind(mask: String) {
    SINGLE("#"),
    I2("##"),
    I3("###"),
    I4("####"),
    I5("#####"),
    O2("##/##"),
    O3("###/###/###"),
    RECT("###/###"),
    CORNER3("##/#."),
    L("#./#./##"),
    J(".#/.#/##"),
    CORNER5("###/#../#.."),
    T("###/.#."),
    S(".##/##."),
    Z("##./.##"),
    PLUS(".#./###/.#."),
    DIAG2("#./.#"),
    DIAG3("#../.#./..#");

    /** Distinct 90-degree rotations of the mask, cells normalised to start at (0, 0). */
    val orientations: List<List<Cell>> = rotations(parse(mask))
}

private val cellOrder = compareBy<Cell>({ it.row }, { it.col })

private fun parse(mask: String): List<Cell> = mask.split("/").flatMapIndexed { row, line ->
    line.indices.filter { line[it] == '#' }.map { Cell(row, it) }
}

private fun rotations(base: List<Cell>): List<List<Cell>> =
    generateSequence(base.sortedWith(cellOrder)) { rotate(it) }.take(4).distinct().toList()

private fun rotate(cells: List<Cell>): List<Cell> {
    val maxRow = cells.maxOf { it.row }
    return cells.map { Cell(it.col, maxRow - it.row) }.sortedWith(cellOrder)
}

data class Piece(val kind: ShapeKind, val orientation: Int) {
    val cells: List<Cell> get() = kind.orientations[orientation]
    val width: Int get() = cells.maxOf { it.col } + 1
    val height: Int get() = cells.maxOf { it.row } + 1
}
