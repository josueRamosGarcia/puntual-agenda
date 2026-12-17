package com.puntual.agenda.reminders.entity

/** Con cuánta anticipación se avisa. El índice sirve para identificar cada alarma. */
enum class ReminderOffset(val minutesBefore: Long, val index: Int) {
    HOURS_24(24 * 60, 0),
    HOURS_12(12 * 60, 1),
    HOURS_3(3 * 60, 2),
    HOURS_1(60, 3),
    MINUTES_10(10, 4);

    companion object {
        /** El aviso que tiene ese índice, o null si no existe. */
        fun fromIndex(index: Int): ReminderOffset? = entries.firstOrNull { it.index == index }
    }
}
