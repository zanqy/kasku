package com.zanqy.kasku.util

data class CsvTable(val header: List<String>, val rows: List<List<String>>)

fun parseCsv(text: String): CsvTable {
    val clean = text.removePrefix("\uFEFF")
    val firstLine = clean.lineSequence().firstOrNull().orEmpty()
    val delimiter = if (firstLine.count { it == ';' } > firstLine.count { it == ',' }) ';' else ','
    val rows = mutableListOf<MutableList<String>>()
    var field = StringBuilder()
    var row = mutableListOf<String>()
    var inQuotes = false
    var i = 0
    while (i < clean.length) {
        val c = clean[i]
        when {
            inQuotes && c == '"' && i + 1 < clean.length && clean[i + 1] == '"' -> { field.append('"'); i++ }
            c == '"' -> inQuotes = !inQuotes
            !inQuotes && c == delimiter -> { row.add(field.toString().trim()); field = StringBuilder() }
            !inQuotes && (c == '\n' || c == '\r') -> {
                if (c == '\r' && i + 1 < clean.length && clean[i + 1] == '\n') i++
                row.add(field.toString().trim()); field = StringBuilder()
                if (row.any { it.isNotBlank() }) rows.add(row)
                row = mutableListOf()
            }
            else -> field.append(c)
        }
        i++
    }
    if (field.isNotEmpty() || row.isNotEmpty()) {
        row.add(field.toString().trim())
        if (row.any { it.isNotBlank() }) rows.add(row)
    }
    if (rows.isEmpty()) return CsvTable(emptyList(), emptyList())
    val header = rows.removeAt(0).map { it.lowercase().replace("_", "").replace(" ", "") }
    return CsvTable(header, rows)
}
